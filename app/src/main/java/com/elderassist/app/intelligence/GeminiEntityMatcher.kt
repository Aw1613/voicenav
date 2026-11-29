package com.elderassist.app.intelligence

import com.elderassist.app.core.localization.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.Locale

/**
 * Intelligent string and phonetic entity matcher powered by Gemini
 * with robust offline Levenshtein similarity fallback.
 */
class GeminiEntityMatcher(
    private val geminiClient: GeminiClient
) {

    /**
     * Matches a spoken contact name against candidate names using Gemini character/phonetic matching,
     * falling back to offline Levenshtein string distance.
     */
    fun matchContact(
        spokenName: String,
        candidateNames: List<String>,
        language: AppLanguage = AppLanguage.ENGLISH
    ): String? {
        val cleanSpoken = HeuristicMatcher.cleanContactSpokenQuery(spokenName)
        if (cleanSpoken.isBlank() || candidateNames.isEmpty()) return null

        // 1. Direct case-insensitive or trimmed match
        candidateNames.firstOrNull { it.trim().equals(cleanSpoken, ignoreCase = true) }?.let { return it }

        // 2. Direct contains or reverse contains
        candidateNames.firstOrNull {
            val candidateClean = it.trim().lowercase(Locale.ROOT)
            val spokenClean = cleanSpoken.lowercase(Locale.ROOT)
            candidateClean == spokenClean || candidateClean == "my $spokenClean" || spokenClean == "my $candidateClean"
        }?.let { return it }

        // 3. Offline Heuristic & Phonetic Matcher
        val dummyCandidates = candidateNames.mapIndexed { idx, name ->
            com.elderassist.app.core.model.ContactCandidate(
                contactId = idx.toLong(),
                lookupKey = idx.toString(),
                displayName = name
            )
        }
        val heuristicResult = HeuristicMatcher.matchContact(cleanSpoken, dummyCandidates)
        when (heuristicResult) {
            is ContactMatchResult.SingleMatch -> return heuristicResult.candidate.displayName
            is ContactMatchResult.MultipleMatches -> return heuristicResult.candidates.first().displayName
            ContactMatchResult.NoMatch -> {}
        }

        // 4. Gemini Character & Phonetic String Matching if configured
        if (geminiClient.isConfigured()) {
            val aiMatched = try {
                runBlocking(Dispatchers.IO) {
                    withTimeoutOrNull(4000L) {
                        queryGeminiForContact(cleanSpoken, candidateNames, language)
                    }
                }
            } catch (_: Exception) {
                null
            }

            if (!aiMatched.isNullOrBlank()) {
                val found = candidateNames.firstOrNull { it.trim().equals(aiMatched.trim(), ignoreCase = true) }
                if (found != null) return found
            }
        }

        return null
    }

    /**
     * Matches a spoken app name against installed launcher application labels using Gemini,
     * falling back to offline Levenshtein similarity.
     */
    fun matchApp(
        spokenAppName: String,
        installedAppLabels: List<String>,
        language: AppLanguage = AppLanguage.ENGLISH
    ): String? {
        val cleanSpoken = spokenAppName.trim()
        if (cleanSpoken.isBlank() || installedAppLabels.isEmpty()) return null

        // 1. Direct heuristic matcher (100% offline, zero-API)
        val heuristicMatch = HeuristicMatcher.matchApp(cleanSpoken, installedAppLabels)
        if (heuristicMatch != null) return heuristicMatch

        // 2. Gemini String Matching if configured
        if (geminiClient.isConfigured()) {
            val aiMatched = try {
                runBlocking(Dispatchers.IO) {
                    withTimeoutOrNull(4000L) {
                        queryGeminiForApp(cleanSpoken, installedAppLabels, language)
                    }
                }
            } catch (_: Exception) {
                null
            }

            if (!aiMatched.isNullOrBlank()) {
                val found = installedAppLabels.firstOrNull { it.trim().equals(aiMatched.trim(), ignoreCase = true) }
                if (found != null) return found
            }
        }

        return null
    }

    private suspend fun queryGeminiForContact(
        spokenName: String,
        candidates: List<String>,
        language: AppLanguage
    ): String? {
        val schema = buildJsonObject {
            put("type", "OBJECT")
            put("properties", buildJsonObject {
                put("matchedName", buildJsonObject { put("type", "STRING") })
            })
            put("required", buildJsonArray {
                add(kotlinx.serialization.json.JsonPrimitive("matchedName"))
            })
        }

        val candidatesList = candidates.distinct().take(60).joinToString("\n") { "- $it" }
        val prompt = """
            You are an intelligent string and phonetic matching assistant for voice commands in an elder-assist mobile app.
            The user spoke the contact name: "$spokenName" (User language: ${language.name}).
            Candidate contacts available on the device:
            $candidatesList

            Task:
            Match the user's spoken name against the candidate list.
            Account for:
            1. Character string variations, e.g. "Choti Masi" matching "Chhoti Maasi" or "Chhotie Masi".
            2. Speech recognition errors, regional accents, slight mispronunciations, or Devanagari/Latin transliterations.
            3. Common familial nicknames or titles (e.g., "Maa", "Mummy", "Mom", "Bhai", "Bhaiya", "Didi", "Kaka", "Aai", "Mavshi").
            
            Return the exact string from the candidate list that the user intended to reach. If no candidate reasonably matches, return an empty string for matchedName.
        """.trimIndent()

        val response = geminiClient.generateStructuredJson(prompt, schema)
        return response.getOrNull()?.let { jsonStr ->
            try {
                val json = Json.parseToJsonElement(jsonStr).jsonObject
                json["matchedName"]?.jsonPrimitive?.content?.trim()?.ifEmpty { null }
            } catch (_: Exception) {
                null
            }
        }
    }

    private suspend fun queryGeminiForApp(
        spokenAppName: String,
        candidates: List<String>,
        language: AppLanguage
    ): String? {
        val schema = buildJsonObject {
            put("type", "OBJECT")
            put("properties", buildJsonObject {
                put("matchedApp", buildJsonObject { put("type", "STRING") })
            })
            put("required", buildJsonArray {
                add(kotlinx.serialization.json.JsonPrimitive("matchedApp"))
            })
        }

        val candidatesList = candidates.distinct().take(80).joinToString("\n") { "- $it" }
        val prompt = """
            You are an intelligent string and phonetic matching assistant for launching apps in an elder-assist mobile app.
            The user wants to open the app: "$spokenAppName" (User language: ${language.name}).
            Installed application labels on the phone:
            $candidatesList

            Task:
            Match the user's spoken app name against the installed apps list.
            Account for:
            1. Short forms, phonetic transcriptions, or speech recognition errors (e.g. "DG locker" -> "DigiLocker", "fon pe" -> "PhonePe", "IRCTC" -> "IRCTC Rail Connect").
            2. Language accent variations in English, Hindi, or Marathi.
            
            Return the exact app label from the installed apps list that the user intended to open. If no candidate reasonably matches, return an empty string for matchedApp.
        """.trimIndent()

        val response = geminiClient.generateStructuredJson(prompt, schema)
        return response.getOrNull()?.let { jsonStr ->
            try {
                val json = Json.parseToJsonElement(jsonStr).jsonObject
                json["matchedApp"]?.jsonPrimitive?.content?.trim()?.ifEmpty { null }
            } catch (_: Exception) {
                null
            }
        }
    }

    /**
     * Fast offline character-level similarity and heuristic metric.
     */
    fun fallbackStringMatch(query: String, candidates: List<String>): String? {
        val dummyCandidates = candidates.mapIndexed { idx, name ->
            com.elderassist.app.core.model.ContactCandidate(
                contactId = idx.toLong(),
                lookupKey = idx.toString(),
                displayName = name
            )
        }
        val match = HeuristicMatcher.matchContact(query, dummyCandidates)
        return when (match) {
            is ContactMatchResult.SingleMatch -> match.candidate.displayName
            is ContactMatchResult.MultipleMatches -> match.candidates.first().displayName
            ContactMatchResult.NoMatch -> null
        }
    }
}

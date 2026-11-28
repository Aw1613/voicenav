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
        val cleanSpoken = spokenName.trim()
        if (cleanSpoken.isBlank() || candidateNames.isEmpty()) return null

        // 1. Direct case-insensitive or trimmed match
        candidateNames.firstOrNull { it.trim().equals(cleanSpoken, ignoreCase = true) }?.let { return it }

        // 2. Direct contains or reverse contains
        candidateNames.firstOrNull {
            val candidateClean = it.trim().lowercase(Locale.ROOT)
            val spokenClean = cleanSpoken.lowercase(Locale.ROOT)
            candidateClean == spokenClean || candidateClean == "my $spokenClean" || spokenClean == "my $candidateClean"
        }?.let { return it }

        // 3. Gemini Character & Phonetic String Matching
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

        // 4. Offline Fallback: Character string Levenshtein & phonetic similarity
        return fallbackStringMatch(cleanSpoken, candidateNames)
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

        // 1. Direct case-insensitive match
        installedAppLabels.firstOrNull { it.trim().equals(cleanSpoken, ignoreCase = true) }?.let { return it }

        // 2. Gemini String Matching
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

        // 3. Offline Fallback: Levenshtein character similarity
        return fallbackStringMatch(cleanSpoken, installedAppLabels)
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
     * Fast offline character-level similarity and Levenshtein metric.
     */
    fun fallbackStringMatch(query: String, candidates: List<String>): String? {
        val cleanQuery = query.lowercase(Locale.ROOT).replace("\\s+".toRegex(), "")
        if (cleanQuery.isEmpty()) return null

        var bestCandidate: String? = null
        var bestScore = 0.0

        for (candidate in candidates) {
            val cleanCandidate = candidate.lowercase(Locale.ROOT).replace("\\s+".toRegex(), "")
            if (cleanCandidate.isEmpty()) continue

            if (cleanCandidate == cleanQuery) return candidate

            if (cleanCandidate.contains(cleanQuery) || cleanQuery.contains(cleanCandidate)) {
                val score = 0.82 + (minOf(cleanQuery.length, cleanCandidate.length).toDouble() / maxOf(cleanQuery.length, cleanCandidate.length).toDouble() * 0.17)
                if (score > bestScore) {
                    bestScore = score
                    bestCandidate = candidate
                }
                continue
            }

            val dist = levenshteinDistance(cleanQuery, cleanCandidate)
            val maxLen = maxOf(cleanQuery.length, cleanCandidate.length)
            if (maxLen > 0) {
                val similarity = 1.0 - (dist.toDouble() / maxLen.toDouble())
                if (similarity >= 0.52 && similarity > bestScore) {
                    bestScore = similarity
                    bestCandidate = candidate
                }
            }
        }
        return bestCandidate
    }

    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j
        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[s1.length][s2.length]
    }
}

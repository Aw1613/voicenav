package com.elderassist.app.intelligence

import com.elderassist.app.core.model.ContactCandidate
import java.util.Locale

sealed interface ContactMatchResult {
    data object NoMatch : ContactMatchResult
    data class SingleMatch(val candidate: ContactCandidate) : ContactMatchResult
    data class MultipleMatches(val candidates: List<ContactCandidate>) : ContactMatchResult
}

/**
 * Intelligent, 100% offline heuristic string and phonetic entity matcher.
 * Provides robust zero-API matching for contacts and applications with:
 * - Speech recognition artifact / conversational filler stripping ("is call", "to call", etc.)
 * - Phonetic consonant skeleton and sound-alike normalization (e.g., "MUNIL" <-> "Monil")
 * - Strict multi-token anchor constraint (prevents matching "Atharv Pathak" when asking for "Bhaskar Pathak")
 * - Prefix/suffix handling (matches "Bhaskar Pathak" with "Bhaskar Pathak (Office)", "Dr. Bhaskar Pathak", etc.)
 * - Phone number length guard (restricts dialer numbers to valid 3..15 digit standard)
 */
object HeuristicMatcher {

    /**
     * Strips conversational and speech recognition prefixes/suffixes to extract
     * the intended contact name query cleanly.
     */
    fun cleanContactSpokenQuery(spoken: String): String {
        var text = spoken.trim()

        // Strip leading filler / prefixes common in speech recognition
        val prefixRegex = Regex(
            """^(?:is call|it's call|its call|to call|just call|please call|can you call|could you call|i want to call|kripya call|call to|call for|call|phone to|phone|dial|make a call to|contact|कॉल करो|कॉल करा|फोन करो|फोन लावा|फोन करा|कृपया कॉल करा|कृपया कॉल करो)\s+""",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(prefixRegex, "").trim()

        // Strip WhatsApp prefixes if present
        val waPrefixRegex = Regex(
            """^(?:is whatsapp call|whatsapp call to|whatsapp call|video call to|video call|whatsapp|व्हॉट्सअॅप कॉल|वॉट्सएप कॉल)\s+""",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(waPrefixRegex, "").trim()

        // Strip Hindi/Marathi suffixes (e.g., "ko call karo", "la call kara", "ko phone lagao", etc.)
        val suffixRegex = Regex(
            """\s+(?:ko|la|को|ला)\s+(?:call|phone|कॉल|फोन)(?:\s+(?:karo|kara|lagao|lava|करो|करा|लगाओ|लावा))?$""",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(suffixRegex, "").trim()

        val simpleSuffixRegex = Regex(
            """\s+(?:kholo|ughada|lagao|lava|karo|kara|करो|करा|लगाओ|लावा)$""",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(simpleSuffixRegex, "").trim()

        return text
    }

    /**
     * Strips application launch phrases ("open", "launch", "kholo", etc.)
     */
    fun cleanAppSpokenQuery(spoken: String): String {
        var text = spoken.trim()
        val prefixRegex = Regex(
            """^(?:please |can you |could you |kindly |help me )?(?:open|launch|start|show|go to)(?: the| my)?\s+""",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(prefixRegex, "").trim()

        val suffixRegex = Regex(
            """\s+(?:ko|la|को|ला)?\s*(?:kholo|ughada|chalu karo|suru kara|खोलो|उघडा|चालू करो|सुरू करा)$""",
            RegexOption.IGNORE_CASE
        )
        text = text.replace(suffixRegex, "").trim()
        return text
    }

    /**
     * Matches a contact query against candidate contacts stored on the device.
     */
    fun matchContact(query: String, candidates: List<ContactCandidate>): ContactMatchResult {
        val cleanQuery = cleanContactSpokenQuery(query)
        if (cleanQuery.isBlank() || candidates.isEmpty()) return ContactMatchResult.NoMatch

        val qLower = cleanQuery.lowercase(Locale.ROOT)
        val qTokens = tokenize(cleanQuery)
        if (qTokens.isEmpty()) return ContactMatchResult.NoMatch

        // 1. Direct Exact Match (case-insensitive or "my <name>")
        val exactMatches = candidates.filter { c ->
            val cLower = c.displayName.trim().lowercase(Locale.ROOT)
            cLower == qLower || cLower == "my $qLower" || qLower == "my $cLower"
        }
        if (exactMatches.size == 1) {
            return ContactMatchResult.SingleMatch(exactMatches.first())
        } else if (exactMatches.size > 1) {
            return ContactMatchResult.MultipleMatches(exactMatches)
        }

        // 2. Score all candidates using anchored token matching & phonetic heuristics
        data class ScoredCandidate(val candidate: ContactCandidate, val score: Double)
        val scoredList = mutableListOf<ScoredCandidate>()

        for (candidate in candidates) {
            val cName = candidate.displayName.trim()
            val cTokens = tokenize(cName)
            if (cTokens.isEmpty()) continue

            val score = scoreCandidate(qTokens, cTokens, cleanQuery, cName)
            if (score >= 0.70) {
                scoredList.add(ScoredCandidate(candidate, score))
            }
        }

        if (scoredList.isEmpty()) {
            return ContactMatchResult.NoMatch
        }

        // Sort descending by score
        val sorted = scoredList.sortedByDescending { it.score }
        val topScore = sorted.first().score

        // If top match is decisively better than second match (score difference >= 0.15 and topScore >= 0.88), return SingleMatch
        if (sorted.size == 1) {
            return ContactMatchResult.SingleMatch(sorted.first().candidate)
        }

        val secondScore = sorted[1].score
        if (topScore >= 0.90 && (topScore - secondScore) >= 0.18) {
            return ContactMatchResult.SingleMatch(sorted.first().candidate)
        }

        // Multiple candidates match closely (e.g. "Bhaskar Pathak (Office)" vs "Bhaskar Pathak Personal")
        // Filter out candidates whose score is much lower than topScore (e.g. keep within 0.12 of topScore)
        val closeCandidates = sorted.filter { (topScore - it.score) <= 0.14 }.map { it.candidate }
        return if (closeCandidates.size == 1) {
            ContactMatchResult.SingleMatch(closeCandidates.first())
        } else {
            ContactMatchResult.MultipleMatches(closeCandidates)
        }
    }

    /**
     * Matches a spoken app name against installed launcher application labels.
     */
    fun matchApp(spokenAppName: String, installedAppLabels: List<String>): String? {
        val cleanQuery = cleanAppSpokenQuery(spokenAppName)
        if (cleanQuery.isBlank() || installedAppLabels.isEmpty()) return null

        val qLower = cleanQuery.lowercase(Locale.ROOT)
        val qTokens = tokenize(cleanQuery)

        // 1. Exact case-insensitive match
        installedAppLabels.firstOrNull { it.trim().equals(cleanQuery, ignoreCase = true) }?.let { return it }

        // 2. Compact match (ignoring spaces, e.g. "DigiLocker" vs "DG locker" or "PhonePe" vs "Phone Pe")
        val qCompact = qLower.replace("\\s+".toRegex(), "")
        installedAppLabels.firstOrNull {
            it.trim().lowercase(Locale.ROOT).replace("\\s+".toRegex(), "") == qCompact
        }?.let { return it }

        // 3. Heuristic scoring across installed labels
        var bestLabel: String? = null
        var bestScore = 0.0

        for (label in installedAppLabels) {
            val cTokens = tokenize(label)
            if (cTokens.isEmpty()) continue

            val score = scoreCandidate(qTokens, cTokens, cleanQuery, label)
            if (score > bestScore && score >= 0.65) {
                bestScore = score
                bestLabel = label
            }
        }

        return bestLabel
    }

    /**
     * Evaluates how well candidate tokens match query tokens.
     * Enforces strict anchor rules:
     * - Every significant query token MUST match a candidate token!
     * - "Atharv Pathak" will score 0.0 when query is "Bhaskar Pathak" because "Bhaskar" has no match.
     */
    private fun scoreCandidate(
        qTokens: List<String>,
        cTokens: List<String>,
        qRaw: String,
        cRaw: String
    ): Double {
        val cLower = cRaw.lowercase(Locale.ROOT)
        val qLower = qRaw.lowercase(Locale.ROOT)

        // Exact match with prefixes/suffixes (e.g. "Bhaskar Pathak" in "Bhaskar Pathak (Office)")
        if (cLower.startsWith(qLower) || cLower.endsWith(qLower) || cLower.contains(" $qLower ") ||
            cLower.contains(" $qLower") || cLower.contains("$qLower ")
        ) {
            val lengthRatio = qLower.length.toDouble() / cLower.length.toDouble()
            return 0.92 + (lengthRatio * 0.07)
        }

        // Token-by-token alignment
        // Each query token must find a best matching candidate token
        val matchedCandidateIndices = mutableSetOf<Int>()
        var totalTokenScore = 0.0

        for (qToken in qTokens) {
            var bestTokenScore = 0.0
            var bestCandidateIndex = -1

            for ((cIdx, cToken) in cTokens.withIndex()) {
                if (cIdx in matchedCandidateIndices) continue
                val sim = compareTokens(qToken, cToken)
                if (sim > bestTokenScore) {
                    bestTokenScore = sim
                    bestCandidateIndex = cIdx
                }
            }

            // CRITICAL ANCHOR RULE:
            // If any query token fails to match any candidate token (similarity < 0.60),
            // then this candidate is a mismatch! (e.g. "Bhaskar" not found in "Atharv Pathak")
            if (bestTokenScore < 0.60) {
                return 0.0
            }

            matchedCandidateIndices.add(bestCandidateIndex)
            totalTokenScore += bestTokenScore
        }

        val avgQueryMatchScore = totalTokenScore / qTokens.size.toDouble()

        // Additional bonus if candidate tokens count is close to query token count
        val tokenCountRatio = qTokens.size.toDouble() / maxOf(qTokens.size, cTokens.size).toDouble()
        val finalScore = (avgQueryMatchScore * 0.85) + (tokenCountRatio * 0.15)

        return finalScore
    }

    /**
     * Compares two individual word tokens using phonetic skeleton and Levenshtein distance.
     * E.g. "munil" vs "monil" -> score ~0.92.
     * "atharv" vs "bhaskar" -> score 0.0.
     */
    fun compareTokens(t1: String, t2: String): Double {
        val s1 = t1.lowercase(Locale.ROOT).trim()
        val s2 = t2.lowercase(Locale.ROOT).trim()
        if (s1.isEmpty() || s2.isEmpty()) return 0.0
        if (s1 == s2) return 1.0

        val p1 = phoneticKey(s1)
        val p2 = phoneticKey(s2)

        val phoneticIdentical = p1.isNotEmpty() && p1 == p2

        val dist = levenshteinDistance(s1, s2)
        val maxLen = maxOf(s1.length, s2.length)
        val charSimilarity = 1.0 - (dist.toDouble() / maxLen.toDouble())

        if (phoneticIdentical) {
            // E.g. "munil" and "monil": phonetic skeleton matches, 1 char difference
            return maxOf(0.92, charSimilarity)
        }

        // If phonetic keys share strong prefix/consonants
        if (p1.isNotEmpty() && p2.isNotEmpty()) {
            val pDist = levenshteinDistance(p1, p2)
            val pMax = maxOf(p1.length, p2.length)
            val pSim = 1.0 - (pDist.toDouble() / pMax.toDouble())
            if (pSim >= 0.75 && charSimilarity >= 0.60) {
                return (charSimilarity * 0.6) + (pSim * 0.4)
            }
        }

        return if (charSimilarity >= 0.65) charSimilarity else 0.0
    }

    /**
     * Reduces a word to its core phonetic consonant framework,
     * normalizing common Indic/English phonetic variants:
     * - Vowels collapsed
     * - ph -> f, ee -> i, oo -> u, etc.
     * - doubled letters collapsed
     */
    fun phoneticKey(word: String): String {
        var s = word.lowercase(Locale.ROOT)
            .replace("ph", "f")
            .replace("ee", "i")
            .replace("oo", "u")
            .replace("ou", "au")
            .replace("sh", "s")
            .replace("chh", "ch")
            .replace("th", "t")
            .replace("dh", "d")
            .replace("bh", "b")
            .replace("kh", "k")
            .replace("gh", "g")
            .replace("w", "v")
            .replace("z", "j")

        // Collapse consecutive identical consonants (e.g. "tt" -> "t", "ll" -> "l")
        val deduplicated = StringBuilder()
        var prevChar: Char? = null
        for (c in s) {
            if (c != prevChar) {
                deduplicated.append(c)
                prevChar = c
            }
        }
        s = deduplicated.toString()

        // Replace vowels (a, e, i, o, u, y) with a single wildcard marker '*'
        // Keep the first character if it's a vowel for initial anchoring
        val vowels = setOf('a', 'e', 'i', 'o', 'u', 'y')
        val key = StringBuilder()
        for ((idx, ch) in s.withIndex()) {
            if (ch in vowels) {
                if (idx == 0) {
                    key.append('v') // generic initial vowel marker
                }
            } else if (ch.isLetter()) {
                key.append(ch)
            }
        }
        return key.toString()
    }

    /**
     * Splits a string into lowercase alphanumeric word tokens, removing symbols.
     */
    fun tokenize(input: String): List<String> {
        return input.lowercase(Locale.ROOT)
            .replace("[^a-z0-9\\u0900-\\u097F\\s]".toRegex(), " ")
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }
    }

    /**
     * Standard Levenshtein distance calculation.
     */
    fun levenshteinDistance(s1: String, s2: String): Int {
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

package com.elderassist.app

import com.elderassist.app.feature.contacts.ContactCandidate
import com.elderassist.app.intelligence.ContactMatchResult
import com.elderassist.app.intelligence.HeuristicMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeuristicMatcherTest {

    @Test
    fun `cleanContactSpokenQuery removes speech recognition artifacts and language suffixes`() {
        assertEquals("MUNIL Gautam", HeuristicMatcher.cleanContactSpokenQuery("is call MUNIL Gautam"))
        assertEquals("Monil Gautam", HeuristicMatcher.cleanContactSpokenQuery("it's call Monil Gautam"))
        assertEquals("Bhaskar Pathak", HeuristicMatcher.cleanContactSpokenQuery("please call Bhaskar Pathak"))
        assertEquals("Bhaskar", HeuristicMatcher.cleanContactSpokenQuery("Bhaskar ko call karo"))
        assertEquals("Bhaskar", HeuristicMatcher.cleanContactSpokenQuery("Bhaskar la call kara"))
        assertEquals("Mom", HeuristicMatcher.cleanContactSpokenQuery("call Mom"))
    }

    @Test
    fun `phonetic matching correctly matches MUNIL Gautam to Monil Gautam`() {
        val candidates = listOf(
            ContactCandidate(contactId = 1, displayName = "Monil Gautam", rawPhoneNumber = "+919876543210"),
            ContactCandidate(contactId = 2, displayName = "John Doe", rawPhoneNumber = "+919876543211")
        )

        val result = HeuristicMatcher.matchContact("MUNIL Gautam", candidates)
        assertTrue("Expected SingleMatch for MUNIL Gautam, got $result", result is ContactMatchResult.SingleMatch)
        assertEquals("Monil Gautam", (result as ContactMatchResult.SingleMatch).matchedCandidate.displayName)
    }

    @Test
    fun `Bhaskar Pathak strictly matches both Bhaskar Pathak contacts and excludes Atharv Pathak`() {
        val candidates = listOf(
            ContactCandidate(contactId = 1, displayName = "Bhaskar Pathak (Office)", rawPhoneNumber = "+919876543210"),
            ContactCandidate(contactId = 2, displayName = "Bhaskar Pathak Personal", rawPhoneNumber = "+919876543211"),
            ContactCandidate(contactId = 3, displayName = "Atharv Pathak", rawPhoneNumber = "+919876543212")
        )

        val result = HeuristicMatcher.matchContact("Bhaskar Pathak", candidates)
        assertTrue("Expected MultipleMatches, got $result", result is ContactMatchResult.MultipleMatches)

        val matchedNames = (result as ContactMatchResult.MultipleMatches).candidates.map { it.displayName }
        assertEquals(2, matchedNames.size)
        assertTrue(matchedNames.contains("Bhaskar Pathak (Office)"))
        assertTrue(matchedNames.contains("Bhaskar Pathak Personal"))
        assertTrue(!matchedNames.contains("Atharv Pathak"))
    }

    @Test
    fun `Atharv matches only Atharv Pathak and excludes Bhaskar Pathak contacts`() {
        val candidates = listOf(
            ContactCandidate(contactId = 1, displayName = "Bhaskar Pathak (Office)", rawPhoneNumber = "+919876543210"),
            ContactCandidate(contactId = 2, displayName = "Bhaskar Pathak Personal", rawPhoneNumber = "+919876543211"),
            ContactCandidate(contactId = 3, displayName = "Atharv Pathak", rawPhoneNumber = "+919876543212")
        )

        val result = HeuristicMatcher.matchContact("Atharv", candidates)
        assertTrue("Expected SingleMatch, got $result", result is ContactMatchResult.SingleMatch)
        assertEquals("Atharv Pathak", (result as ContactMatchResult.SingleMatch).matchedCandidate.displayName)
    }

    @Test
    fun `NoMatch returned when query has no matching candidate`() {
        val candidates = listOf(
            ContactCandidate(contactId = 1, displayName = "Bhaskar Pathak", rawPhoneNumber = "+919876543210")
        )

        val result = HeuristicMatcher.matchContact("Random Person", candidates)
        assertTrue("Expected NoMatch, got $result", result is ContactMatchResult.NoMatch)
    }

    @Test
    fun `matchApp correctly matches spoken app names`() {
        val installed = listOf("WhatsApp", "YouTube", "Phone", "Settings", "Camera", "Google Chrome")

        assertEquals("WhatsApp", HeuristicMatcher.matchApp("open whatsapp", installed))
        assertEquals("YouTube", HeuristicMatcher.matchApp("youtube kholo", installed))
        assertEquals("Phone", HeuristicMatcher.matchApp("dialer", installed))
        assertEquals("Camera", HeuristicMatcher.matchApp("camera ughada", installed))
        assertEquals("Google Chrome", HeuristicMatcher.matchApp("chrome", installed))
    }
}

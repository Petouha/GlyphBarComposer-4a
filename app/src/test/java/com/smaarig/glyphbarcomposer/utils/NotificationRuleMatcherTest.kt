package com.smaarig.glyphbarcomposer.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRuleMatcherTest {

    @Test
    fun `blank keywords match everything`() {
        assertTrue(NotificationRuleMatcher.matchesKeywords("Hello", null))
        assertTrue(NotificationRuleMatcher.matchesKeywords("Hello", ""))
        assertTrue(NotificationRuleMatcher.matchesKeywords("Hello", "   "))
        assertTrue(NotificationRuleMatcher.matchesKeywords(null, null))
    }

    @Test
    fun `null text matches only when no keywords`() {
        assertFalse(NotificationRuleMatcher.matchesKeywords(null, "marie"))
        assertFalse(NotificationRuleMatcher.matchesKeywords("", "marie"))
    }

    @Test
    fun `any keyword matches - case insensitive contains`() {
        assertTrue(NotificationRuleMatcher.matchesKeywords("Marie Dupont", "marie"))
        assertTrue(NotificationRuleMatcher.matchesKeywords("Message from Boss", "marie, boss"))
        assertTrue(NotificationRuleMatcher.matchesKeywords("URGENT: call me", "urgent"))
        assertFalse(NotificationRuleMatcher.matchesKeywords("Marie Dupont", "boss, jean"))
    }

    @Test
    fun `keywords are trimmed and empty entries ignored`() {
        assertTrue(NotificationRuleMatcher.matchesKeywords("hello world", " , hello , "))
        assertFalse(NotificationRuleMatcher.matchesKeywords("hello world", " , , "))
    }

    @Test
    fun `specificity: channel beats category, keywords add up, wildcard loses to app-specific`() {
        assertEquals(2, NotificationRuleMatcher.specificity("com.instagram", "channel_1", null, null))
        assertEquals(0, NotificationRuleMatcher.specificity("com.instagram", null, null, null))
        assertEquals(1, NotificationRuleMatcher.specificity("com.instagram", null, "marie", null))
        assertEquals(2, NotificationRuleMatcher.specificity("com.instagram", null, "marie", "urgent"))
        assertEquals(4, NotificationRuleMatcher.specificity("com.instagram", "channel_1", "marie", "urgent"))
        // wildcard hook: even with 2 keyword rules it stays below any app-specific hook
        assertEquals(-1, NotificationRuleMatcher.specificity("*", null, "maghla", "urgent"))
        assertTrue(
            NotificationRuleMatcher.specificity("com.instagram", null, null, null) >
                NotificationRuleMatcher.specificity("*", null, "maghla", null)
        )
    }
}

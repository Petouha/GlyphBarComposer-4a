package com.smaarig.glyphbarcomposer.utils

/**
 * Pure matching logic for notification hook rules (Essentials-style).
 * Kept side-effect free so it can be unit-tested without Android.
 */
object NotificationRuleMatcher {

    /**
     * Returns true when [keywords] is null/blank (no condition) or when ANY
     * comma-separated keyword appears in [text] (case-insensitive contains).
     */
    fun matchesKeywords(text: String?, keywords: String?): Boolean {
        if (keywords.isNullOrBlank()) return true
        if (text.isNullOrBlank()) return false
        val haystack = text.lowercase()
        return keywords
            .split(',')
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .any { it in haystack }
    }

    /**
     * Specificity score of a hook: a precise channel beats a broad category,
     * each keyword condition adds specificity, and an app-specific hook always
     * beats a wildcard ("all apps") hook. When several hooks match the same
     * notification, only the most specific ones trigger.
     */
    fun specificity(
        packageName: String,
        channelId: String?,
        titleKeywords: String?,
        textKeywords: String?
    ): Int {
        var score = 0
        if (!channelId.isNullOrEmpty()) score += 2
        if (!titleKeywords.isNullOrBlank()) score += 1
        if (!textKeywords.isNullOrBlank()) score += 1
        if (packageName == "*") score -= 3
        return score
    }
}

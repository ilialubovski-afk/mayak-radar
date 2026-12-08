package com.mayak.radar.util

object AntiSpam {
    private val urlRegex = Regex("(https?://|www\\.|t\\.me/|wa\\.me/|\\.[a-z]{2,4}/)", RegexOption.IGNORE_CASE)
    private val phoneRegex = Regex("(\\+?\\d[\\d\\s\\-()]{6,}\\d)")
    private val profanityRegex = Regex(
        "\\b(бля[тд]?\\w*|сук[аи]\\w*|ху[йяеи]\\w*|пизд\\w*|еба[тнл]\\w*|ёб\\w*|муда[кч]\\w*|fuck\\w*|shit\\w*|bitch\\w*)\\b",
        RegexOption.IGNORE_CASE
    )

    fun containsForbiddenContent(text: String): Boolean {
        if (text.isBlank()) return false
        return urlRegex.containsMatchIn(text) ||
            phoneRegex.containsMatchIn(text) ||
            profanityRegex.containsMatchIn(text)
    }
}

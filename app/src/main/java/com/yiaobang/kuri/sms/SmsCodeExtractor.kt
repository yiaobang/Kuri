package com.yiaobang.kuri.sms

/**
 * Presentation-only extraction of the verification code (or a short headline)
 * shown in the recent-forward list. Never affects matching or delivery.
 */
object SmsCodeExtractor {

    /** 4 to 8 digit runs that are not part of a longer number. */
    private val CODE = Regex("(?<!\\d)\\d{4,8}(?!\\d)")

    /** Prefers a 6-digit code, otherwise the first candidate found. */
    fun extractCode(body: String): String? {
        val candidates = CODE.findAll(body).map { it.value }.toList()
        if (candidates.isEmpty()) return null
        return candidates.firstOrNull { it.length == 6 } ?: candidates.first()
    }

    /** First non-blank line, used when the message carries no code at all. */
    fun headline(body: String, fallback: String): String =
        body.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty().ifBlank { fallback }
}

package com.yiaobang.kuri.sms

import com.yiaobang.kuri.data.Keyword
import java.text.Normalizer

/** Unicode NFKC + case-insensitive substring matching for CJK / English keywords. */
object KeywordMatcher {

    fun normalize(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFKC).lowercase()

    /** Returns the first enabled keyword hit, or null when nothing matched. */
    fun match(body: String, keywords: List<Keyword>): String? {
        val normalizedBody = normalize(body)
        return keywords.firstOrNull { keyword ->
            keyword.enabled && keyword.text.isNotBlank() && normalizedBody.contains(normalize(keyword.text))
        }?.text
    }
}

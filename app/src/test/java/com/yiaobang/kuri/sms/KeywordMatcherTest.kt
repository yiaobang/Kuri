package com.yiaobang.kuri.sms

import com.yiaobang.kuri.data.Keyword
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Pure-JVM tests for the keyword filtering core (no Android framework needed). */
class KeywordMatcherTest {

    @Test
    fun normalize_appliesNfkcAndLowercase() {
        assertEquals("验证码", KeywordMatcher.normalize("验证码"))
        assertEquals("verification code", KeywordMatcher.normalize("VERIFICATION CODE"))
        // NFKC folds full-width ASCII and the full-width space into half-width.
        assertEquals("verification code", KeywordMatcher.normalize("ＶＥＲＩＦＩＣＡＴＩＯＮ　ＣＯＤＥ"))
        // NFKC folds half-width katakana to full-width.
        assertEquals("コード", KeywordMatcher.normalize("ｺｰﾄﾞ"))
    }

    @Test
    fun match_returnsFirstEnabledHit() {
        val keywords = listOf(
            Keyword("1", "验证码"),
            Keyword("2", "one-time password"),
        )
        assertEquals("验证码", KeywordMatcher.match("您的验证码是 482913", keywords))
    }

    @Test
    fun match_isCaseInsensitiveAndNfkcAware() {
        val keywords = listOf(Keyword("en", "verification code"))
        assertEquals(
            "verification code",
            KeywordMatcher.match("YOUR VERIFICATION CODE IS 1234", keywords),
        )
        assertEquals(
            "verification code",
            KeywordMatcher.match("ＹＯＵＲ　ＶＥＲＩＦＩＣＡＴＩＯＮ　ＣＯＤＥ", keywords),
        )
    }

    @Test
    fun match_skipsDisabledAndBlankKeywords() {
        val keywords = listOf(
            Keyword("off", "验证码", enabled = false),
            Keyword("blank", "   "),
            Keyword("on", "認証コード"),
        )
        assertEquals("認証コード", KeywordMatcher.match("認証コード: 1234", keywords))
    }

    @Test
    fun match_returnsNullWhenNothingMatches() {
        val keywords = listOf(
            Keyword("zh", "验证码"),
            Keyword("en", "one-time password"),
        )
        assertNull(KeywordMatcher.match("超市促销信息，满一百减二十", keywords))
        assertNull(KeywordMatcher.match("hello world", emptyList()))
    }

    @Test
    fun match_returnsOriginalKeywordTextNotNormalizedForm() {
        val original = "ＶＥＲＩＦＩＣＡＴＩＯＮ　ＣＯＤＥ"
        val keywords = listOf(Keyword("1", original))
        // The caller displays/logs the returned value, so it must be the raw text.
        assertEquals(original, KeywordMatcher.match("your verification code is 1234", keywords))
    }
}

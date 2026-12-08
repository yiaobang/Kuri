package com.yiaobang.kuri.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure-JVM tests for settings defaults, validation and persisted-value guards. */
class SettingsTest {

    @Test
    fun defaultSettings_areSafeAndConservative() {
        val s = Settings()
        assertFalse(s.enabled)
        assertEquals(MailProvider.GMAIL, s.provider)
        assertEquals(MailSubjectMode.DEVICE_MODEL, s.mailSubjectMode)
        assertEquals("", s.customMailSubject)
        assertTrue(s.lowBatteryAlert)
        assertEquals(Settings.DEFAULT_LOW_BATTERY_PERCENT, s.lowBatteryPercent)
        assertFalse(s.forwardAll)
        assertFalse(s.notificationFallback)
        assertFalse(s.isConfigComplete)
    }

    @Test
    fun isConfigComplete_requiresSenderPasswordAndRecipient() {
        val complete = Settings(
            senderEmail = "user@gmail.com",
            appPassword = "abcdefghijklmnop", // exactly 16
            recipients = listOf("dest@gmail.com"),
        )
        assertTrue(complete.isConfigComplete)

        assertFalse(complete.copy(senderEmail = "  ").isConfigComplete)
        assertFalse(complete.copy(appPassword = "short").isConfigComplete)
        assertFalse(complete.copy(recipients = emptyList()).isConfigComplete)
    }

    @Test
    fun isConfigComplete_appPasswordMinimumIsSixteenChars() {
        val base = Settings(senderEmail = "u@gmail.com", recipients = listOf("d@gmail.com"))
        assertFalse(base.copy(appPassword = "a".repeat(15)).isConfigComplete)
        assertTrue(base.copy(appPassword = "a".repeat(16)).isConfigComplete)
    }

    @Test
    fun providerHosts_useSslOnPort465ReadyValues() {
        assertEquals("smtp.gmail.com", MailProvider.GMAIL.host)
        assertEquals("smtp.qq.com", MailProvider.QQ.host)
        assertEquals("smtp.163.com", MailProvider.NETEASE.host)
    }

    @Test
    fun defaultKeywords_coverAllThreeLanguages() {
        val defaults = Settings.DEFAULT_KEYWORDS
        assertEquals(6, defaults.size)
        assertTrue(defaults.all { it.enabled })
        val texts = defaults.map { it.text }
        assertTrue("验证码" in texts)
        assertTrue("確認コード" in texts)
        assertTrue("認証コード" in texts)
        assertTrue("認証番号" in texts)
        assertTrue("verification code" in texts)
        assertTrue("one-time password" in texts)
    }

    @Test
    fun lowBatteryBounds_orderAndDefaultInsideRange() {
        assertTrue(Settings.MIN_LOW_BATTERY_PERCENT < Settings.MAX_LOW_BATTERY_PERCENT)
        assertTrue(Settings.DEFAULT_LOW_BATTERY_PERCENT >= Settings.MIN_LOW_BATTERY_PERCENT)
        assertTrue(Settings.DEFAULT_LOW_BATTERY_PERCENT <= Settings.MAX_LOW_BATTERY_PERCENT)
    }
}

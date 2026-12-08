package com.yiaobang.kuri.mail

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pure-JVM tests for the device-model mail subject composition. */
class MailSubjectFactoryTest {

    @Test
    fun combinesMakerAndModelWhenDistinct() {
        assertEquals("Google Pixel 8", MailSubjectFactory.deviceLabel("Pixel 8", "Google", "Kuri"))
    }

    @Test
    fun dropsMakerWhenModelAlreadyStartsWithIt() {
        // ROMs often report model = "samsung SM-S918B" or "Xiaomi 13".
        assertEquals(
            "samsung SM-S918B",
            MailSubjectFactory.deviceLabel("samsung SM-S918B", "samsung", "Kuri"),
        )
        assertEquals("Google Pixel 8", MailSubjectFactory.deviceLabel("Google Pixel 8", "Google", "Kuri"))
    }

    @Test
    fun keepsMakerWhenModelDoesNotStartWithIt() {
        assertEquals(
            "samsung SM-S918B",
            MailSubjectFactory.deviceLabel("SM-S918B", "samsung", "Kuri"),
        )
    }

    @Test
    fun makerPrefixCheckIsCaseInsensitive() {
        // Maker is prefix ignoring case -> dedup, keep the model verbatim.
        assertEquals(
            "google Pixel 8",
            MailSubjectFactory.deviceLabel("google Pixel 8", "GOOGLE", "Kuri"),
        )
        assertEquals(
            "GOOGLE Pixel 8",
            MailSubjectFactory.deviceLabel("GOOGLE Pixel 8", "google", "Kuri"),
        )
        // Maker is not a prefix -> keep both, joined.
        assertEquals(
            "GOOGLE Pixel 8",
            MailSubjectFactory.deviceLabel("Pixel 8", "GOOGLE", "Kuri"),
        )
    }

    @Test
    fun blankModel_fallsBackToMaker() {
        assertEquals("Google", MailSubjectFactory.deviceLabel("", "Google", "Kuri"))
    }

    @Test
    fun bothBlank_fallsBackToAppName() {
        assertEquals("Kuri", MailSubjectFactory.deviceLabel("", "", "Kuri"))
    }

    @Test
    fun blankMaker_usesModelAlone() {
        assertEquals("Pixel 8", MailSubjectFactory.deviceLabel("Pixel 8", "", "Kuri"))
    }
}

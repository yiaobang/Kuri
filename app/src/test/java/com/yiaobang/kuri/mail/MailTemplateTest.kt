package com.yiaobang.kuri.mail

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Regression tests for the mail templates that live in resources.
 *
 * These read strings.xml from disk (no Android framework / Context needed) so
 * the low-battery TEST wording cannot silently drift back into the real-alert
 * wording — the exact bug where a test mail claimed the battery was "below"
 * the threshold.
 */
class MailTemplateTest {

    @Test
    fun lowBatteryTestBody_usesThresholdThenBatteryInEveryLocale() {
        val threshold = 30
        val battery = 48

        for (locale in LOCALES) {
            val template = stringValue(locale, "low_battery_test_mail_body")

            // Exactly two positional int placeholders, in the documented order.
            assertTrue(
                "[$locale] must format threshold as %1\$d",
                template.contains("%1\$d"),
            )
            assertTrue(
                "[$locale] must format battery as %2\$d",
                template.contains("%2\$d"),
            )

            val rendered = String.format(Locale.ROOT, template, threshold, battery)
            assertTrue(
                "[$locale] rendered body must contain the threshold value: $rendered",
                rendered.contains("30%"),
            )
            assertTrue(
                "[$locale] rendered body must contain the battery value: $rendered",
                rendered.contains("48%"),
            )
            assertTrue(
                "[$locale] threshold must appear before battery: $rendered",
                rendered.indexOf("30%") < rendered.indexOf("48%"),
            )
        }
    }

    @Test
    fun lowBatteryTestBody_isTestWordingNotRealAlertWording() {
        for (locale in LOCALES) {
            val testBody = stringValue(locale, "low_battery_test_mail_body")
            val alertBody = stringValue(locale, "low_battery_mail_body")

            assertTrue(
                "[$locale] test and alert bodies must be distinct templates",
                testBody != alertBody,
            )

            val rendered = String.format(
                Locale.ROOT,
                testBody,
                30,
                48,
            ).lowercase(Locale.ROOT)

            // The test body must never claim the battery actually dropped below.
            assertFalse(
                "[$locale] test body must not carry the real-alert phrasing: $rendered",
                rendered.contains("below") ||
                    rendered.contains("低于") ||
                    rendered.contains("下回っ"),
            )
        }
    }

    @Test
    fun lowBatteryTestSubject_existsInEveryLocale() {
        for (locale in LOCALES) {
            val subject = stringValue(locale, "low_battery_test_mail_subject")
            assertTrue("[$locale] test subject must not be blank", subject.isNotBlank())
        }
    }

    @Test
    fun realAlertBody_keepsBatteryThenThresholdOrder() {
        // The real alert (ForwardWorker path) calls sendLowBattery(settings, level),
        // where the template's %1$d is the live level and %2$d is the threshold.
        for (locale in LOCALES) {
            val template = stringValue(locale, "low_battery_mail_body")
            assertTrue("[$locale] alert needs %1\$d", template.contains("%1\$d"))
            assertTrue("[$locale] alert needs %2\$d", template.contains("%2\$d"))

            val rendered = String.format(Locale.ROOT, template, 48, 30)
            assertTrue("[$locale] alert shows live battery first: $rendered", rendered.indexOf("48%") < rendered.indexOf("30%"))
        }
    }

    private fun stringValue(localeDir: String, name: String): String {
        val file = findStrings(localeDir)
        val factory = DocumentBuilderFactory.newInstance().apply {
            // Local, trusted project file; keep the parser simple and offline.
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        val doc = factory.newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        for (i in 0 until nodes.length) {
            val node = nodes.item(i)
            if (node.attributes?.getNamedItem("name")?.nodeValue == name) {
                return node.textContent
            }
        }
        throw AssertionError("Missing string '$name' in $localeDir/strings.xml")
    }

    private fun findStrings(localeDir: String): File {
        var dir: File? = File(System.getProperty("user.dir") ?: ".")
        while (dir != null) {
            listOf(
                File(dir, "app/src/main/res/$localeDir/strings.xml"),
                File(dir, "src/main/res/$localeDir/strings.xml"),
            ).firstOrNull { it.isFile }?.let { return it }
            dir = dir.parentFile
        }
        throw AssertionError("Cannot locate $localeDir/strings.xml from ${System.getProperty("user.dir")}")
    }

    private companion object {
        val LOCALES = listOf("values", "values-zh-rCN", "values-ja")
    }
}

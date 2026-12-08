package com.yiaobang.kuri.util

import android.content.res.Resources
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** System-locale by default; in-app override persisted by AppCompatDelegate. */
object LocaleManager {

    fun currentTag(): String = AppCompatDelegate.getApplicationLocales().toLanguageTags()

    /**
     * The tag actually in effect. When no in-app override is set this falls back
     * to the system locale, so callers can show a concrete language name
     * ("简体中文") instead of repeating "跟随系统".
     */
    fun effectiveTag(): String {
        val explicit = currentTag()
        if (explicit.isNotBlank()) return explicit
        val locales = Resources.getSystem().configuration.locales
        return if (locales.isEmpty) "" else locales[0].toLanguageTag()
    }

    fun apply(tag: String) {
        AppCompatDelegate.setApplicationLocales(
            if (tag.isBlank()) LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(tag)
        )
    }
}

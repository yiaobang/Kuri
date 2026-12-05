package com.yiaobang.kuri.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/** System-locale by default; in-app override persisted by AppCompatDelegate. */
object LocaleManager {

    fun currentTag(): String = AppCompatDelegate.getApplicationLocales().toLanguageTags()

    fun apply(tag: String) {
        AppCompatDelegate.setApplicationLocales(
            if (tag.isBlank()) LocaleListCompat.getEmptyLocaleList()
            else LocaleListCompat.forLanguageTags(tag)
        )
    }
}

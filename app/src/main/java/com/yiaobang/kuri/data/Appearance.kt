package com.yiaobang.kuri.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** User-facing appearance preference; SYSTEM follows the OS light/dark setting. */
enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

/**
 * Plain (non-encrypted) store for the appearance preference. It must be readable
 * synchronously before the first frame, so it deliberately avoids the async
 * Keystore-backed settings store and contains no secrets.
 */
class AppearanceStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private val modeFlow = MutableStateFlow(load())
    val themeMode: StateFlow<ThemeMode> = modeFlow.asStateFlow()

    fun current(): ThemeMode = modeFlow.value

    fun set(mode: ThemeMode) {
        prefs.edit { putString(KEY_MODE, mode.name) }
        modeFlow.value = mode
    }

    private fun load(): ThemeMode = runCatching {
        ThemeMode.valueOf(prefs.getString(KEY_MODE, ThemeMode.SYSTEM.name).orEmpty())
    }.getOrDefault(ThemeMode.SYSTEM)

    private companion object {
        const val FILE_NAME = "kuri_appearance"
        const val KEY_MODE = "theme_mode"
    }
}

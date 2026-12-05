package com.yiaobang.kuri

import android.app.Application
import com.yiaobang.kuri.data.AppearanceStore

/**
 * Kicks off the lightweight container on Dispatchers.IO; no foreground service is started.
 * Keystore-backed EncryptedSharedPreferences is never touched on the main thread.
 * The appearance store is plain prefs and is created eagerly so the first frame
 * can resolve the user's light/dark preference synchronously.
 */
class KuriApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.appearanceStore = AppearanceStore(this)
        AppContainer.initAsync(this)
    }
}

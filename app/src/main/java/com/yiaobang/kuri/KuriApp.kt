package com.yiaobang.kuri

import android.app.Application

/**
 * Kicks off the lightweight container on Dispatchers.IO; no foreground service is started.
 * Keystore-backed EncryptedSharedPreferences is never touched on the main thread.
 */
class KuriApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initAsync(this)
    }
}

package com.yiaobang.kuri

import android.app.Application

/** Initializes the lightweight container once; no foreground service is started. */
class KuriApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}

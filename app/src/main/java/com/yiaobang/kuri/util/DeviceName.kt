package com.yiaobang.kuri.util

import android.content.Context
import android.os.Build
import android.provider.Settings

/**
 * Reads the user's own device name in real time, in priority order:
 *
 * 1. `Settings.Global.DEVICE_NAME` — the name the user set in system settings;
 * 2. `Settings.Secure["bluetooth_name"]` — still present on most ROMs;
 * 3. `Build.MODEL` — last resort.
 */
object DeviceName {

    fun read(context: Context): String {
        val resolver = context.contentResolver
        val global = runCatching {
            Settings.Global.getString(resolver, Settings.Global.DEVICE_NAME)
        }.getOrNull()
        if (!global.isNullOrBlank()) return global.trim()

        val bluetooth = runCatching {
            Settings.Secure.getString(resolver, BLUETOOTH_NAME)
        }.getOrNull()
        if (!bluetooth.isNullOrBlank()) return bluetooth.trim()

        return Build.MODEL.trim()
    }

    private const val BLUETOOTH_NAME = "bluetooth_name"
}

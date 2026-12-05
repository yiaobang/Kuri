package com.yiaobang.kuri.util

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.yiaobang.kuri.sms.KuriNotificationListener

/** Read-only permission snapshot for the home status card. */
class PermissionChecker(private val context: Context) {

    fun smsGranted(): Boolean = granted(Manifest.permission.RECEIVE_SMS) &&
        granted(Manifest.permission.READ_SMS)

    fun phoneGranted(): Boolean = granted(Manifest.permission.READ_PHONE_STATE)

    fun batteryOptimizationIgnored(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        val manager = context.getSystemService(PowerManager::class.java) ?: return true
        return manager.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun notificationAccessGranted(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ).orEmpty()
        val component = ComponentName(context, KuriNotificationListener::class.java)
        return enabled.split(':').any { it == component.flattenToString() }
    }

    private fun granted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

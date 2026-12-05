package com.yiaobang.kuri.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import com.yiaobang.kuri.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Optional spare-phone low-battery email, at most once every 12 hours. */
class BatteryLowReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BATTERY_LOW) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AppContainer.init(context)
                val settings = AppContainer.settingsStore.load()
                if (!settings.enabled || !settings.lowBatteryAlert) return@launch

                val battery = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
                val level = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
                // Charging devices never drop a low-battery alarm; skip to be safe.
                val status = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)
                    ?: BatteryManager.BATTERY_STATUS_UNKNOWN
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                if (charging || level > settings.lowBatteryPercent) return@launch

                val now = System.currentTimeMillis()
                if (now - AppContainer.settingsStore.lastBatteryAlertAt() < COOLDOWN_MS) return@launch

                AppContainer.settingsStore.markBatteryAlert(now)
                AppContainer.workScheduler.enqueueLowBattery()
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        const val COOLDOWN_MS = 12L * 60 * 60 * 1000
    }
}

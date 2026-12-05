package com.yiaobang.kuri.work

import android.content.Context
import android.os.BatteryManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yiaobang.kuri.AppContainer

/**
 * Low-frequency (periodic, 45 min) battery sweep that replaces any
 * high-frequency ACTION_BATTERY_CHANGED listening. Runs only while the user
 * has forwarding enabled; fires the low-battery mail through the same
 * cooldown + threshold rules as the ACTION_BATTERY_LOW broadcast path.
 */
class BatteryCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        AppContainer.init(applicationContext)
        val settings = AppContainer.settingsStore.load()
        if (!settings.enabled || !settings.lowBatteryAlert) return Result.success()

        val battery =
            applicationContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val level = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
        val status = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        if (charging || level > settings.lowBatteryPercent) return Result.success()

        val now = System.currentTimeMillis()
        if (now - AppContainer.settingsStore.lastBatteryAlertAt() < BatteryLowReceiver.COOLDOWN_MS) {
            return Result.success()
        }

        AppContainer.settingsStore.markBatteryAlert(now)
        AppContainer.workScheduler.enqueueLowBattery()
        return Result.success()
    }
}

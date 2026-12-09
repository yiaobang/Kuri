package com.yiaobang.kuri.work

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.data.Settings

/**
 * Single low-battery evaluation used by every trigger:
 * the dynamically registered ACTION_BATTERY_CHANGED receiver in the running
 * foreground service, the rare ACTION_BATTERY_LOW broadcast, the 45-min
 * periodic sweep and the immediate re-check after the user edits the
 * threshold. Lightweight by design: one settings read + one battery read.
 */
object BatteryAlerts {

    /** Snapshot of what matters; derived either from the sticky intent or the service. */
    data class BatteryState(val level: Int, val charging: Boolean)

    /** Extract level/charging straight from an ACTION_BATTERY_CHANGED intent. */
    fun stateFromIntent(intent: Intent): BatteryState {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(
            BatteryManager.EXTRA_STATUS,
            BatteryManager.BATTERY_STATUS_UNKNOWN,
        )
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        return BatteryState(
            level = percent,
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL,
        )
    }

    /** Fallback read via BatteryManager properties (workers, settings page). */
    fun readState(context: Context): BatteryState {
        val battery =
            context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val level = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
        val status = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        return BatteryState(
            level = level,
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL,
        )
    }

    /**
     * Checks the rules and, when they all pass, submits the one-shot
     * WorkManager low-battery email. Returns true when an alert was queued.
     *
     * The cooldown stamp is NOT written here — the delivery worker re-validates
     * against live battery state right before sending and stamps the cooldown
     * only after a mail actually went out. That keeps the 12h window honest:
     * a deferred worker whose alert no longer applies (battery recovered,
     * threshold lowered, plugged in) is silently dropped without burning the
     * cooldown.
     *
     * @param respectCooldown false only for the explicit user test button.
     */
    suspend fun evaluateAndSubmit(
        context: Context,
        state: BatteryState? = null,
        settings: Settings? = null,
        respectCooldown: Boolean = true,
    ): Boolean {
        AppContainer.init(context)
        val s = settings ?: AppContainer.settingsStore.load()
        if (!s.enabled || !s.lowBatteryAlert) return false

        val snapshot = state ?: readState(context)
        if (snapshot.charging) {
            if (snapshot.level >= s.lowBatteryPercent + RECOVERY_MARGIN_PERCENT &&
                AppContainer.settingsStore.lastBatteryAlertAt() != 0L
            ) {
                AppContainer.settingsStore.markBatteryAlert(0L)
            }
            return false
        }
        if (snapshot.level <= 0) return false
        if (snapshot.level > s.lowBatteryPercent) return false

        val now = System.currentTimeMillis()
        if (respectCooldown &&
            now - AppContainer.settingsStore.lastBatteryAlertAt() < BatteryLowReceiver.COOLDOWN_MS
        ) return false

        AppContainer.workScheduler.enqueueLowBattery()
        return true
    }

    private const val RECOVERY_MARGIN_PERCENT = 10
}

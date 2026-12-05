package com.yiaobang.kuri.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** System low-battery broadcast (rare, fires near the OS-defined level); backs up the service receiver. */
class BatteryLowReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BATTERY_LOW) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                BatteryAlerts.evaluateAndSubmit(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val COOLDOWN_MS = 12L * 60 * 60 * 1000
    }
}

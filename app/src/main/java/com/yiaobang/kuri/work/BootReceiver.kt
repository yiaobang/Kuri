package com.yiaobang.kuri.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.yiaobang.kuri.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Re-arms persisted WorkManager jobs after the spare phone reboots. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AppContainer.init(context)
                AppContainer.workScheduler.reschedulePending()
            } finally {
                pending.finish()
            }
        }
    }
}

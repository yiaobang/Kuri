package com.yiaobang.kuri.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Low-frequency (periodic, 45 min) battery sweep that backs up the real-time
 * receiver in the running service. Runs only while the user has forwarding
 * enabled; shares the exact threshold/charging/cooldown rules with every
 * other trigger.
 */
class BatteryCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        BatteryAlerts.evaluateAndSubmit(applicationContext)
        return Result.success()
    }
}

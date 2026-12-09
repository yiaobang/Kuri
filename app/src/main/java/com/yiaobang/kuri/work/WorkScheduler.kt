package com.yiaobang.kuri.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.yiaobang.kuri.data.ForwardLog
import java.util.concurrent.TimeUnit

/** Enqueues durable, network-constrained delivery jobs with exponential backoff. */
class WorkScheduler(context: Context) {

    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)

    fun enqueue(log: ForwardLog, replace: Boolean = false) {
        workManager.enqueueUniqueWork(
            "forward_${log.id}",
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            buildRequest(
                Data.Builder()
                    .putString(KEY_KIND, KIND_FORWARD)
                    .putString(KEY_LOG_ID, log.id)
                    .build()
            ),
        )
    }

    fun enqueueLowBattery() {
        workManager.enqueueUniqueWork(
            WORK_LOW_BATTERY,
            ExistingWorkPolicy.KEEP,
            buildRequest(
                Data.Builder()
                    .putString(KEY_KIND, KIND_BATTERY)
                    .putString(KEY_LOG_ID, "")
                    .build()
            ),
        )
    }

    fun cancelLowBattery() {
        workManager.cancelUniqueWork(WORK_LOW_BATTERY)
    }

    /**
     * Arms or disarms the low-frequency battery sweep (45 min periodic).
     * Only active while the user keeps forwarding enabled — never a
     * standalone poller.
     */
    fun updateBatteryMonitoring(active: Boolean) {
        if (active) {
            workManager.enqueueUniquePeriodicWork(
                PERIODIC_BATTERY_CHECK,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<BatteryCheckWorker>(45, TimeUnit.MINUTES)
                    .addTag(TAG_KURI)
                    .build()
            )
        } else {
            workManager.cancelUniqueWork(PERIODIC_BATTERY_CHECK)
        }
    }

    private fun buildRequest(data: Data) = OneTimeWorkRequestBuilder<ForwardWorker>()
        .setInputData(data)
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
        .addTag(TAG_KURI)
        .build()

    companion object {
        const val KEY_KIND = "kind"
        const val KEY_LOG_ID = "log_id"
        const val KIND_FORWARD = "forward"
        const val KIND_BATTERY = "battery"
        private const val TAG_KURI = "kuri_delivery"
        private const val BACKOFF_SECONDS = 30L
        private const val WORK_LOW_BATTERY = "low_battery_alert"
        private const val PERIODIC_BATTERY_CHECK = "kuri_battery_check"
    }
}

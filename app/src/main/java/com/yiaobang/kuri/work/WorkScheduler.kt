package com.yiaobang.kuri.work

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import com.yiaobang.kuri.data.LogStore
import java.util.concurrent.TimeUnit

/** Enqueues durable, network-constrained delivery jobs with exponential backoff. */
class WorkScheduler(context: Context) {

    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)
    private val logs: LogStore get() = com.yiaobang.kuri.AppContainer.logStore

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
            "low_battery_alert",
            ExistingWorkPolicy.KEEP,
            buildRequest(
                Data.Builder()
                    .putString(KEY_KIND, KIND_BATTERY)
                    .putString(KEY_LOG_ID, "")
                    .build()
            ),
        )
    }

    /** Called after BOOT_COMPLETED to re-arm unfinished deliveries. */
    fun reschedulePending() {
        logs.list()
            .filter { it.status != ForwardStatus.SENT }
            .forEach { enqueue(it) }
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
    }
}

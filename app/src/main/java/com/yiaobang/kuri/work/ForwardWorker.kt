package com.yiaobang.kuri.work

import android.content.Context
import android.os.BatteryManager
import android.os.PowerManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.data.ForwardStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Performs the real SMTP call off the main thread; failures are retried with backoff. */
class ForwardWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        AppContainer.init(applicationContext)
        val kind = inputData.getString(WorkScheduler.KEY_KIND) ?: WorkScheduler.KIND_FORWARD
        val logId = inputData.getString(WorkScheduler.KEY_LOG_ID).orEmpty()
        val settings = AppContainer.settingsStore.load()

        val powerManager =
            applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "kuri:smtp_send",
        )?.apply {
            setReferenceCounted(false)
            acquire(WAKELOCK_TIMEOUT_MS)
        }

        try {
            when (kind) {
                WorkScheduler.KIND_BATTERY -> {
                    val battery =
                        applicationContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
                    val level = battery?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: 100
                    AppContainer.smtpSender.sendLowBattery(settings, level)
                }
                else -> {
                    val log = AppContainer.logStore.find(logId)
                        ?: return@withContext Result.failure()
                    AppContainer.smtpSender.sendForward(log, settings)
                }
            }
            if (logId.isNotBlank()) {
                AppContainer.logStore.update(logId, ForwardStatus.SENT, null)
                if (kind != WorkScheduler.KIND_BATTERY) AppContainer.statsStore.recordSent()
            }
            Result.success()
        } catch (e: Exception) {
            val message = e.message?.take(300) ?: e.javaClass.simpleName
            if (logId.isNotBlank()) {
                AppContainer.logStore.update(logId, ForwardStatus.FAILED, message)
            }
            if (runAttemptCount >= MAX_ATTEMPTS) Result.failure() else Result.retry()
        } finally {
            // Strict timeout already guards acquisition; release immediately in
            // every path so the CPU is never held longer than the send itself.
            runCatching { if (wakeLock?.isHeld == true) wakeLock.release() }
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 12

        /** Hard ceiling for the send-phase wake lock; fails safe via auto-release. */
        const val WAKELOCK_TIMEOUT_MS = 15_000L
    }
}

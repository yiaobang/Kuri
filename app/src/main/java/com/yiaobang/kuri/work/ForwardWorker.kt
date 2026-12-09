package com.yiaobang.kuri.work

import android.content.Context
import android.os.PowerManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.data.ForwardStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.mail.AuthenticationFailedException
import javax.mail.internet.AddressException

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
                    // The enqueue-time judgment can be hours stale (Doze,
                    // network constraint). Re-validate against live state so
                    // the mail never claims "43% is below the 35% threshold":
                    // skip when recovered, charging, disabled, or inside the
                    // cooldown; stamp the cooldown only after a real send.
                    val current = BatteryAlerts.readState(applicationContext)
                    val cooldownOk = System.currentTimeMillis() -
                        AppContainer.settingsStore.lastBatteryAlertAt() >=
                        BatteryLowReceiver.COOLDOWN_MS
                    val stillLow = settings.enabled && settings.lowBatteryAlert &&
                        !current.charging && current.level > 0 &&
                        current.level <= settings.lowBatteryPercent && cooldownOk
                    if (stillLow) {
                        AppContainer.smtpSender.sendLowBattery(settings, current.level)
                        AppContainer.settingsStore.markBatteryAlert(System.currentTimeMillis())
                    }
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
            val permanent = isPermanentError(e)
            val exhausted = runAttemptCount >= MAX_ATTEMPTS
            if ((permanent || exhausted) && logId.isNotBlank()) {
                AppContainer.logStore.update(logId, ForwardStatus.FAILED, message)
            }
            if (permanent || exhausted) Result.failure() else Result.retry()
        } finally {
            // Strict timeout already guards acquisition; release immediately in
            // every path so the CPU is never held longer than the send itself.
            runCatching { if (wakeLock?.isHeld == true) wakeLock.release() }
        }
    }

    private fun isPermanentError(error: Throwable): Boolean = when (error) {
        is AuthenticationFailedException,
        is AddressException,
        is IllegalStateException -> true
        else -> false
    }

    private companion object {
        const val MAX_ATTEMPTS = 12

        /** Hard ceiling for the send-phase wake lock; exceeds SmtpSender timeouts. */
        const val WAKELOCK_TIMEOUT_MS = 75_000L
    }
}

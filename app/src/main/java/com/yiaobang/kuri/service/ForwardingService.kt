package com.yiaobang.kuri.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.yiaobang.kuri.R
import com.yiaobang.kuri.work.BatteryAlerts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Lightweight keep-alive foreground service, started and stopped ONLY by the
 * user toggling the master switch in the UI. No BOOT_COMPLETED, no auto start:
 * it exists purely to keep the process alive during screen-off standby so the
 * manifest-registered SMS receiver keeps firing. It does no polling and no CPU
 * work of its own; its only passive duty is the sticky ACTION_BATTERY_CHANGED
 * receiver for real-time low-battery alerting while the user keeps it running.
 */
class ForwardingService : Service() {

    /**
     * Dynamically registered (never in the manifest). The sticky broadcast
     * fires immediately on registration, so the first low-battery judgment
     * happens the moment the service starts; afterwards every battery change
     * triggers a lightweight check.
     */
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != Intent.ACTION_BATTERY_CHANGED) return
            val state = BatteryAlerts.stateFromIntent(intent)
            val pending = goAsync()
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    BatteryAlerts.evaluateAndSubmit(context, state)
                } finally {
                    pending.finish()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(batteryReceiver) }
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val enabled = wasUserEnabled()
        // Enter foreground first so the service always satisfies the FGS contract.
        // The icon mirrors the real gateway state: awake while forwarding is on,
        // asleep for the short window where the switch is already off.
        startInForeground(awake = enabled)
        // Manual-control guarantee: if the master switch is off (or was flipped
        // off before a sticky restart replayed this service), leave immediately.
        if (!enabled) {
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }
        // Sticky only while the user wants forwarding on; a system kill after
        // pressure restarts the no-op foreground state, not any work.
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun wasUserEnabled(): Boolean =
        getSharedPreferences(ENABLED_PROBE, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)

    private fun startInForeground(awake: Boolean) {
        val notification = buildNotification(awake)
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING,
        )
    }

    private fun buildNotification(awake: Boolean): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(
                if (awake) R.drawable.ic_stat_kuri_awake else R.drawable.ic_stat_kuri_asleep,
            )
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(getString(R.string.service_notification_text))
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()

    private fun stopForegroundAndSelf() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.service_notification_channel),
            NotificationManager.IMPORTANCE_MIN,
        ).apply {
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "kuri_service"
        private const val NOTIFICATION_ID = 1001

        /** Cheap probe shared with HomeViewModel; avoids touching EncryptedSharedPreferences. */
        const val ENABLED_PROBE = "kuri_service_state"
        const val KEY_ENABLED = "enabled"

        fun start(context: Context) {
            val app = context.applicationContext
            app.getSharedPreferences(ENABLED_PROBE, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENABLED, true).apply()
            app.startForegroundService(Intent(app, ForwardingService::class.java))
        }

        fun stop(context: Context) {
            val app = context.applicationContext
            app.getSharedPreferences(ENABLED_PROBE, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENABLED, false).apply()
            app.stopService(Intent(app, ForwardingService::class.java))
        }
    }
}

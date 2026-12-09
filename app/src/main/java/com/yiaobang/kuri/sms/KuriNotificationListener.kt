package com.yiaobang.kuri.sms

import android.app.Notification
import android.content.ComponentName
import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.yiaobang.kuri.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Optional RCS / rich-message fallback, deduplicated against the SMS_RECEIVED path. */
class KuriNotificationListener : NotificationListenerService() {

    private val listenerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        if (!isSmsPackage(notification.packageName)) return
        if (notification.isOngoing) return
        if (notification.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = notification.notification.extras ?: return
        val title = extras.getString(Notification.EXTRA_TITLE).orEmpty().trim()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val smallText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val text = bigText.ifBlank { smallText }.trim()
        val body = when {
            text.isBlank() -> title
            title.isNotBlank() && !text.contains(title, ignoreCase = true) -> "$title: $text"
            else -> text
        }
        if (body.isBlank()) return

        listenerScope.launch {
            AppContainer.init(this@KuriNotificationListener)
            if (!AppContainer.settingsStore.load().notificationFallback) return@launch

            // The pipeline applies the slot gate: with every slot selected an
            // unidentifiable notification still passes, with a partial selection
            // it is skipped so a message can never be attributed to the wrong card.
            ForwardingPipeline.process(
                context = this@KuriNotificationListener,
                sender = title,
                body = body,
                slot = NotificationSlotResolver.resolve(this@KuriNotificationListener, notification),
            )
        }
    }

    /**
     * Rebind ONLY while the user's master switch is on and the notification
     * fallback is enabled. With the switch off the listener stays disconnected —
     * no silent reconnect, no background wake-ups.
     */
    override fun onListenerDisconnected() {
        listenerScope.launch {
            AppContainer.init(this@KuriNotificationListener)
            val settings = AppContainer.settingsStore.load()
            if (settings.enabled && settings.notificationFallback) {
                requestRebind(ComponentName(this@KuriNotificationListener, KuriNotificationListener::class.java))
            }
        }
    }

    override fun onDestroy() {
        listenerScope.cancel()
        super.onDestroy()
    }

    private fun isSmsPackage(packageName: String): Boolean {
        if (packageName in SMS_PACKAGES) return true
        val defaultSms = runCatching { Telephony.Sms.getDefaultSmsPackage(this) }.getOrNull()
        return !defaultSms.isNullOrBlank() && packageName == defaultSms
    }

    private companion object {
        val SMS_PACKAGES = setOf(
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.android.mms",
        )
    }
}

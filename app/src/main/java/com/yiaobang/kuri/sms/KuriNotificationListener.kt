package com.yiaobang.kuri.sms

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.R

/** Optional RCS / rich-message fallback, deduplicated against the SMS_RECEIVED path. */
class KuriNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        if (notification.packageName !in SMS_PACKAGES) return
        if (notification.isOngoing) return
        if (notification.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        AppContainer.init(this)
        if (!AppContainer.settingsStore.load().notificationFallback) return

        val extras = notification.notification.extras ?: return
        val title = extras.getString(Notification.EXTRA_TITLE).orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val body = when {
            text.isBlank() -> title
            title.isNotBlank() && !text.contains(title, ignoreCase = true) -> "$title: $text"
            else -> text
        }

        ForwardingPipeline.process(
            context = this,
            sender = title,
            body = body,
            simLabel = getString(R.string.sim_unknown),
        )
    }

    private companion object {
        val SMS_PACKAGES = setOf(
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.android.mms",
        )
    }
}

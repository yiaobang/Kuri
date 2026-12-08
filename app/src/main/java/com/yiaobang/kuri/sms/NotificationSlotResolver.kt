package com.yiaobang.kuri.sms

import android.content.Context
import android.service.notification.StatusBarNotification

/**
 * Best-effort slot detection for the notification fallback (RCS / rich
 * messages). System messaging apps put the subscription or slot index in the
 * notification extras; when neither is present the source stays unknown and
 * [SlotFilter] decides whether the message may pass.
 */
object NotificationSlotResolver {

    fun resolve(context: Context, sbn: StatusBarNotification): ResolvedSlot {
        val extras = sbn.notification?.extras ?: return SimIdResolver.unknown(context)
        val slots = SimSlotRepository.activeSlots(context)

        val subscriptionId = firstInt(extras, SUBSCRIPTION_KEYS)
        if (subscriptionId != ResolvedSlot.UNKNOWN_SUBSCRIPTION_ID) {
            val known = slots.firstOrNull { it.subscriptionId == subscriptionId }
            return if (known != null) {
                SimIdResolver.fromSlot(context, known)
            } else {
                SimIdResolver.ofSubscriptionId(context, subscriptionId)
            }
        }

        val slotIndex = firstInt(extras, SLOT_KEYS)
        if (slotIndex >= 0) {
            val known = slots.firstOrNull { it.slotIndex == slotIndex }
            if (known != null) return SimIdResolver.fromSlot(context, known)
        }
        return SimIdResolver.unknown(context)
    }

    private fun firstInt(extras: android.os.Bundle, keys: List<String>): Int {
        keys.forEach { key ->
            val value = runCatching { extras.getInt(key, -1) }.getOrDefault(-1)
            if (value != -1) return value
        }
        return -1
    }

    private val SUBSCRIPTION_KEYS = listOf(
        "subscriptionId",
        "subscription",
        "android.telephony.extra.SUBSCRIPTION_INDEX",
    )

    private val SLOT_KEYS = listOf(
        "simSlotIndex",
        "slotIndex",
        "android.telephony.extra.SLOT_INDEX",
    )
}

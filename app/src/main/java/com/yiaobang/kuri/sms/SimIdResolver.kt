package com.yiaobang.kuri.sms

import android.content.Context
import android.content.Intent
import com.yiaobang.kuri.R

/**
 * Resolves the sending slot of a message from broadcast extras and, when
 * permitted, from [android.telephony.SubscriptionManager].
 *
 * Produces both the human label (`SIM 1` / `eSIM`) and the compact mail-subject
 * token (`SIM1` / `eSIM`). The token stays empty for an unknown slot so the
 * subject never renders a placeholder such as `[SIM?]`.
 */
object SimIdResolver {

    fun resolve(context: Context, intent: Intent): ResolvedSlot {
        val subscriptionId = readSubscriptionId(intent)
        if (subscriptionId != ResolvedSlot.UNKNOWN_SUBSCRIPTION_ID) {
            val known = SimSlotRepository.activeSlots(context)
                .firstOrNull { it.subscriptionId == subscriptionId }
            return if (known != null) fromSlot(context, known) else ofSubscriptionId(context, subscriptionId)
        }

        // No subscription id on the broadcast: fall back to the physical slot
        // index, which the platform still exposes on most devices.
        val slotIndex = readSlotIndex(intent)
        if (slotIndex >= 0) {
            val known = SimSlotRepository.activeSlots(context)
                .firstOrNull { it.slotIndex == slotIndex }
            if (known != null) return fromSlot(context, known)
            return physical(context, slotIndex)
        }
        return unknown(context)
    }

    fun fromSlot(context: Context, slot: SimSlot): ResolvedSlot = ResolvedSlot(
        subscriptionId = slot.subscriptionId,
        label = when {
            slot.isEmbedded -> context.getString(R.string.sim_esim)
            slot.slotIndex >= 0 -> context.getString(R.string.sim_slot, slot.slotIndex + 1)
            else -> context.getString(R.string.sim_unknown)
        },
        token = when {
            slot.isEmbedded -> context.getString(R.string.mail_subject_slot_esim)
            slot.slotIndex >= 0 -> context.getString(R.string.mail_subject_slot_sim, slot.slotIndex + 1)
            else -> ""
        },
    )

    /** Subscription id is known but the platform gave no usable slot details. */
    fun ofSubscriptionId(context: Context, subscriptionId: Int): ResolvedSlot = ResolvedSlot(
        subscriptionId = subscriptionId,
        label = context.getString(R.string.sim_unknown),
        token = "",
    )

    fun physical(context: Context, slotIndex: Int): ResolvedSlot = ResolvedSlot(
        subscriptionId = ResolvedSlot.UNKNOWN_SUBSCRIPTION_ID,
        label = context.getString(R.string.sim_slot, slotIndex + 1),
        token = context.getString(R.string.mail_subject_slot_sim, slotIndex + 1),
    )

    /** Notification fallback with no slot information at all. */
    fun unknown(context: Context): ResolvedSlot = ResolvedSlot(
        subscriptionId = ResolvedSlot.UNKNOWN_SUBSCRIPTION_ID,
        label = context.getString(R.string.sim_unknown),
        token = "",
    )

    fun readSubscriptionId(intent: Intent): Int {
        var id = intent.getIntExtra(EXTRA_SUBSCRIPTION, -1)
        if (id == -1) id = intent.getIntExtra(LEGACY_SUBSCRIPTION, -1)
        return id
    }

    private fun readSlotIndex(intent: Intent): Int {
        var slotIndex = intent.getIntExtra(EXTRA_SLOT, -1)
        if (slotIndex == -1) slotIndex = intent.getIntExtra("slot", -1)
        if (slotIndex == -1) slotIndex = intent.getIntExtra("simSlot", -1)
        return slotIndex
    }

    private const val EXTRA_SUBSCRIPTION = "android.telephony.extra.SUBSCRIPTION_INDEX"
    private const val LEGACY_SUBSCRIPTION = "subscription"
    private const val EXTRA_SLOT = "android.telephony.extra.SLOT_INDEX"
}

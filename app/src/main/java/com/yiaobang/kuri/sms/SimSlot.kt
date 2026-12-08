package com.yiaobang.kuri.sms

/**
 * One currently active subscription as reported by [android.telephony.SubscriptionManager].
 * Raw platform data only — every user-visible label is composed in the UI layer
 * from string resources, never baked in here.
 */
data class SimSlot(
    val subscriptionId: Int,
    val slotIndex: Int,
    val isEmbedded: Boolean,
    val carrierName: String,
    val displayName: String,
)

/**
 * Slot identity resolved for a single incoming message.
 *
 * [token] is the compact bracket token used by the mail subject
 * (`SIM1` / `eSIM`). It stays empty whenever the platform did not expose a
 * usable slot, so the subject never renders an unknown placeholder.
 */
data class ResolvedSlot(
    val subscriptionId: Int,
    val label: String,
    val token: String,
) {
    companion object {
        const val UNKNOWN_SUBSCRIPTION_ID = -1
    }
}

/**
 * Pure slot-selection rules shared by the receiver, the notification fallback
 * and the settings UI. Kept free of Android types so it stays unit-testable.
 */
object SlotFilter {

    /**
     * Effective selection for the current set of active slots.
     *
     * `null` means "never configured" and resolves to every available slot.
     * A stored set that no longer intersects the available slots (the selected
     * SIM was removed or disabled) safely resets to all available slots too.
     */
    fun resolveSelection(stored: Set<Int>?, available: Set<Int>): Set<Int> = when {
        available.isEmpty() -> emptySet()
        stored == null -> available
        else -> {
            val intersection = stored.intersect(available)
            if (intersection.isEmpty()) available else intersection
        }
    }

    /**
     * Whether a message from [subscriptionId] may continue down the pipeline.
     *
     * An unknown source is only allowed while every available slot is selected;
     * with a partial selection it is dropped so a message can never be
     * attributed to the wrong card.
     */
    fun allows(stored: Set<Int>?, available: Set<Int>, subscriptionId: Int): Boolean {
        // No readable subscription data at all: filtering is impossible, so do
        // not silently break forwarding on devices that hide the list.
        if (available.isEmpty()) return true
        val selection = resolveSelection(stored, available)
        if (subscriptionId == ResolvedSlot.UNKNOWN_SUBSCRIPTION_ID) {
            return selection.size == available.size
        }
        return subscriptionId in selection
    }

    /**
     * Selection after toggling one slot, or `null` when the toggle would empty
     * the selection and must therefore be rejected.
     */
    fun toggle(current: Set<Int>, available: Set<Int>, subscriptionId: Int): Set<Int>? {
        if (subscriptionId !in available) return current
        val next = if (subscriptionId in current) {
            current - subscriptionId
        } else {
            current + subscriptionId
        }
        return if (next.isEmpty()) null else next
    }

    fun isAllSelected(selection: Set<Int>, available: Set<Int>): Boolean =
        available.isNotEmpty() && selection.size == available.size
}

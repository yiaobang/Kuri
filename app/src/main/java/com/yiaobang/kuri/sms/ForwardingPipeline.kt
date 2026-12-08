package com.yiaobang.kuri.sms

import android.content.Context
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.data.ForwardLog
import java.util.UUID

/** Shared match → deduplicate → log → enqueue path for SMS and notification fallback. */
object ForwardingPipeline {

    fun process(context: Context, sender: String, body: String, slot: ResolvedSlot): Boolean {
        if (body.isBlank()) return false
        AppContainer.init(context)
        val settings = AppContainer.settingsStore.load()
        if (!settings.enabled) return false

        // Slot dimension first: a message from an unselected card is dropped
        // silently — no mail, no forwarding record.
        val available = SimSlotRepository.activeSubscriptionIds(context)
        if (!SlotFilter.allows(settings.selectedSubscriptionIds, available, slot.subscriptionId)) {
            return false
        }

        val matchedKeyword = if (settings.forwardAll) {
            null
        } else {
            KeywordMatcher.match(body, settings.keywords) ?: return false
        }

        val fingerprint = AppContainer.dedupStore.fingerprint(sender, body)
        if (AppContainer.dedupStore.isDuplicate(fingerprint)) return false
        AppContainer.dedupStore.remember(fingerprint)

        val log = ForwardLog(
            id = UUID.randomUUID().toString(),
            sender = sender,
            simLabel = slot.label,
            slotToken = slot.token,
            body = body,
            matchedKeyword = matchedKeyword,
            receivedAt = System.currentTimeMillis(),
        )
        AppContainer.logStore.add(log)
        AppContainer.workScheduler.enqueue(log)
        return true
    }
}

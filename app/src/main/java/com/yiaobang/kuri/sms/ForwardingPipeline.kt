package com.yiaobang.kuri.sms

import android.content.Context
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.data.ForwardLog
import java.util.UUID

/** Shared match → deduplicate → log → enqueue path for SMS and notification fallback. */
object ForwardingPipeline {

    fun process(context: Context, sender: String, body: String, simLabel: String): Boolean {
        if (body.isBlank()) return false
        AppContainer.init(context)
        val settings = AppContainer.settingsStore.load()
        if (!settings.enabled) return false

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
            simLabel = simLabel,
            body = body,
            matchedKeyword = matchedKeyword,
            receivedAt = System.currentTimeMillis(),
        )
        AppContainer.logStore.add(log)
        AppContainer.workScheduler.enqueue(log)
        return true
    }
}

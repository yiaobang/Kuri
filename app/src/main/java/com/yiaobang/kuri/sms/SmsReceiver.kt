package com.yiaobang.kuri.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Event-driven SMS entry point; goAsync() keeps the broadcast alive during IO. */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (!SmsParser.isSmsReceived(intent)) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val sms = SmsParser.parse(intent) ?: return@launch
                ForwardingPipeline.process(
                    context = context,
                    sender = sms.sender,
                    body = sms.body,
                    simLabel = SimIdResolver.resolve(context, intent),
                )
            } catch (e: Exception) {
                // Never leak message content or credentials into logcat.
                android.util.Log.w(TAG, "SMS processing failed: ${e.javaClass.simpleName}")
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        const val TAG = "KuriSmsReceiver"
    }
}

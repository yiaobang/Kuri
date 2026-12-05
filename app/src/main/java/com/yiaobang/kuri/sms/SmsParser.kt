package com.yiaobang.kuri.sms

import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsMessage

data class ParsedSms(val sender: String, val body: String)

/** Reassembles every PDU part in the broadcast before any keyword matching. */
object SmsParser {

    @Suppress("DEPRECATION")
    fun parse(intent: Intent): ParsedSms? {
        val rawPdus = intent.extras?.get("pdus") as? Array<*> ?: return null
        val format = intent.getStringExtra("format")
        val messages = rawPdus.mapNotNull { raw ->
            val pdu = raw as? ByteArray ?: return@mapNotNull null
            @Suppress("DEPRECATION")
            if (format == null) SmsMessage.createFromPdu(pdu) else SmsMessage.createFromPdu(pdu, format)
        }
        if (messages.isEmpty()) return null

        return ParsedSms(
            sender = messages.firstOrNull()?.displayOriginatingAddress.orEmpty(),
            body = messages.joinToString(separator = "") { it.messageBody.orEmpty() },
        )
    }

    fun isSmsReceived(intent: Intent): Boolean =
        intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION
}

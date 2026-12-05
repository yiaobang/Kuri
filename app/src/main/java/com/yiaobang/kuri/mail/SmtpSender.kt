package com.yiaobang.kuri.mail

import android.content.Context
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.Settings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

/** Direct SMTP-over-SSL transport for Gmail / QQ / 163. No relay server or SDK. */
class SmtpSender(private val context: Context) {

    fun sendForward(log: ForwardLog, settings: Settings) {
        val pattern = context.getString(R.string.date_time_pattern)
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
        val time = formatter.format(Instant.ofEpochMilli(log.receivedAt).atZone(ZoneId.systemDefault()))
        val meta = context.getString(R.string.forward_footer, log.simLabel, time)
        send(
            subject = log.sender.ifBlank { context.getString(R.string.unknown_number) },
            body = "${log.body}\n\n$meta",
            settings = settings,
        )
    }

    fun sendTest(settings: Settings) {
        send(
            subject = context.getString(R.string.test_mail_subject),
            body = context.getString(R.string.test_mail_body),
            settings = settings,
        )
    }

    fun sendLowBattery(settings: Settings, actualLevel: Int) {
        send(
            subject = context.getString(R.string.low_battery_mail_subject),
            body = context.getString(
                R.string.low_battery_mail_body,
                actualLevel,
                settings.lowBatteryPercent,
            ),
            settings = settings,
        )
    }

    private fun send(subject: String, body: String, settings: Settings) {
        if (settings.senderEmail.isBlank() || settings.appPassword.length < 16 || settings.recipients.isEmpty()) {
            throw IllegalStateException(context.getString(R.string.error_incomplete_config))
        }

        val props = Properties().apply {
            put("mail.smtp.host", settings.provider.host)
            put("mail.smtp.port", PORT)
            put("mail.smtp.ssl.enable", "true")
            put("mail.smtp.socketFactory.port", PORT)
            put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
            put("mail.smtp.socketFactory.fallback", "false")
            put("mail.smtp.auth", "true")
            put("mail.smtp.connectiontimeout", "20000")
            put("mail.smtp.timeout", "20000")
            put("mail.smtp.writetimeout", "20000")
        }
        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication =
                PasswordAuthentication(settings.senderEmail, settings.appPassword)
        })

        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(settings.senderEmail, context.getString(R.string.app_name)))
            setRecipients(
                Message.RecipientType.TO,
                settings.recipients.map { InternetAddress(it.trim()) }.toTypedArray()
            )
            this.subject = subject
            setText(body, Charsets.UTF_8.name())
            saveChanges()
        }

        val transport = session.getTransport("smtp")
        try {
            transport.connect(settings.senderEmail, settings.appPassword)
            transport.sendMessage(message, message.allRecipients)
        } finally {
            transport.close()
        }
    }

    private companion object {
        const val PORT = "465"
    }
}

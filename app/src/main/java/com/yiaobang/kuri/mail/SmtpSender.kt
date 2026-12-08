package com.yiaobang.kuri.mail

import android.content.Context
import android.os.Build
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.MailSubjectMode
import com.yiaobang.kuri.data.Settings
import com.yiaobang.kuri.util.DeviceName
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

/**
 * Pure composition of the forwarded-mail subject from device identifiers.
 * Kept free of Android / Context references so it can be unit-tested on the JVM.
 * Inputs are expected to be already trimmed by the caller.
 */
internal object MailSubjectFactory {
    fun deviceLabel(model: String, maker: String, fallback: String): String = when {
        model.isEmpty() -> if (maker.isEmpty()) fallback else maker
        maker.isEmpty() || model.startsWith(maker, ignoreCase = true) -> model
        else -> "$maker $model"
    }
}

/** Direct SMTP-over-SSL transport for Gmail / QQ / 163. No relay server or SDK. */
class SmtpSender(private val context: Context) {

    fun sendForward(log: ForwardLog, settings: Settings) {
        val pattern = context.getString(R.string.date_time_pattern)
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
        val time = formatter.format(Instant.ofEpochMilli(log.receivedAt).atZone(ZoneId.systemDefault()))
        val meta = context.getString(R.string.forward_footer, log.simLabel, time)
        send(
            subject = when (settings.mailSubjectMode) {
                MailSubjectMode.DEVICE_MODEL -> deviceSubject(log.slotToken)
                MailSubjectMode.CUSTOM -> settings.customMailSubject.ifBlank { deviceSubject(log.slotToken) }
            },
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

    /**
     * One-tap test mail: uses the real alert channel but with test-specific
     * wording, so the body never claims the battery is actually below the
     * threshold. The threshold comes from the saved settings, matching what
     * the real alert uses.
     */
    fun sendLowBatteryTest(settings: Settings, actualLevel: Int) {
        send(
            subject = context.getString(R.string.low_battery_test_mail_subject),
            body = context.getString(
                R.string.low_battery_test_mail_body,
                settings.lowBatteryPercent,
                actualLevel,
            ),
            settings = settings,
        )
    }

    /**
     * Forwarded-mail subject: the user's own device name, with the sending slot
     * appended in brackets when the platform identified it — e.g.
     * `Galaxy S22[SIM1]`. An unknown slot adds nothing at all, never a
     * placeholder such as `[SIM?]`.
     */
    private fun deviceSubject(slotToken: String): String {
        val name = deviceName()
        if (slotToken.isBlank()) return name
        return context.getString(R.string.mail_subject_with_slot, name, slotToken)
    }

    /** Live device name from system settings, with the model chain as last resort. */
    private fun deviceName(): String = DeviceName.read(context).ifBlank {
        MailSubjectFactory.deviceLabel(
            model = Build.MODEL.trim(),
            maker = Build.MANUFACTURER.trim(),
            fallback = context.getString(R.string.app_name),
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

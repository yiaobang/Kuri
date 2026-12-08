package com.yiaobang.kuri.data

/** Supported SMTP providers; all use SSL on port 465. */
enum class MailProvider(val host: String) {
    GMAIL("smtp.gmail.com"),
    QQ("smtp.qq.com"),
    NETEASE("smtp.163.com"),
}

/** A single user-defined verification-code keyword. */
data class Keyword(
    val id: String,
    val text: String,
    val enabled: Boolean = true,
)

/** How the forwarded-mail subject is produced. */
enum class MailSubjectMode { DEVICE_MODEL, CUSTOM }

/** Immutable snapshot of all user preferences consumed by both UI and receivers. */
data class Settings(
    val enabled: Boolean = false,
    val provider: MailProvider = MailProvider.GMAIL,
    val senderEmail: String = "",
    val appPassword: String = "",
    val recipients: List<String> = emptyList(),
    val keywords: List<Keyword> = DEFAULT_KEYWORDS,
    val forwardAll: Boolean = false,
    /**
     * Subscription ids the user chose to monitor. `null` means "never
     * configured" and behaves as "every available slot"; an explicit set is
     * always intersected with the currently active slots at read time.
     */
    val selectedSubscriptionIds: Set<Int>? = null,
    val notificationFallback: Boolean = false,
    val lowBatteryAlert: Boolean = true,
    val lowBatteryPercent: Int = DEFAULT_LOW_BATTERY_PERCENT,
    val mailSubjectMode: MailSubjectMode = MailSubjectMode.DEVICE_MODEL,
    val customMailSubject: String = "",
) {
    val isConfigComplete: Boolean
        get() = senderEmail.isNotBlank() && appPassword.length >= 16 && recipients.isNotEmpty()

    companion object {
        /** Alert threshold bounds; the UI slider steps in 5% increments. */
        const val MIN_LOW_BATTERY_PERCENT = 10
        const val MAX_LOW_BATTERY_PERCENT = 50
        const val DEFAULT_LOW_BATTERY_PERCENT = 15

        /** Fixed tri-language defaults; never translated or replaced by UI locale. */
        val DEFAULT_KEYWORDS: List<Keyword> = listOf(
            Keyword("default_zh_1", "验证码"),
            Keyword("default_ja_1", "確認コード"),
            Keyword("default_ja_2", "認証コード"),
            Keyword("default_ja_3", "認証番号"),
            Keyword("default_en_1", "verification code"),
            Keyword("default_en_2", "one-time password"),
        )
    }
}

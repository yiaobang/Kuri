package com.yiaobang.kuri.ui.settings

import com.yiaobang.kuri.data.Keyword
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.data.MailSubjectMode
import com.yiaobang.kuri.data.ThemeMode

data class SettingsUiState(
    val enabled: Boolean = false,
    val provider: MailProvider = MailProvider.GMAIL,
    val senderEmail: String = "",
    val appPassword: String = "",
    val recipientsText: String = "",
    val keywords: List<Keyword> = emptyList(),
    val forwardAll: Boolean = false,
    val notificationFallback: Boolean = false,
    val lowBatteryAlert: Boolean = true,
    val lowBatteryPercent: Int = 15,
    val mailSubjectMode: MailSubjectMode = MailSubjectMode.DEVICE_MODEL,
    val customMailSubject: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val languageTag: String = "",
    val passwordVisible: Boolean = false,
    val isTesting: Boolean = false,
    val configComplete: Boolean = false,
)

/** One-time snackbar event, consumed once by the Route composable. */
data class SettingsEffect(val text: String)

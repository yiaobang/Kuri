package com.yiaobang.kuri.ui.settings

import com.yiaobang.kuri.data.Keyword

data class SettingsUiState(
    val enabled: Boolean = false,
    val senderEmail: String = "",
    val appPassword: String = "",
    val recipientsText: String = "",
    val keywords: List<Keyword> = emptyList(),
    val forwardAll: Boolean = false,
    val notificationFallback: Boolean = false,
    val lowBatteryAlert: Boolean = true,
    val languageTag: String = "",
    val passwordVisible: Boolean = false,
    val isTesting: Boolean = false,
    val configComplete: Boolean = false,
    val smsPermissionGranted: Boolean = false,
    val phonePermissionGranted: Boolean = false,
    val batteryOptimizationIgnored: Boolean = false,
    val notificationAccessGranted: Boolean = false,
)

/** One-time snackbar event, consumed once by the Route composable. */
data class SettingsEffect(val text: String)

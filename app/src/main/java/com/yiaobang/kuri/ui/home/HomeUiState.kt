package com.yiaobang.kuri.ui.home

import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.MailProvider

data class HomeUiState(
    val enabled: Boolean = false,
    val provider: MailProvider = MailProvider.GMAIL,
    val totalSent: Int = 0,
    val todaySent: Int = 0,
    val logs: List<ForwardLog> = emptyList(),
    val smsGranted: Boolean = false,
    val phoneGranted: Boolean = false,
    val simSlotReady: Boolean = false,
    val batteryExempt: Boolean = false,
    val configComplete: Boolean = false,
) {
    val allReady: Boolean
        get() = smsGranted && phoneGranted && simSlotReady && batteryExempt && configComplete
}

data class HomeEffect(val text: String)

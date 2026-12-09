package com.yiaobang.kuri.ui.home

import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.sms.SimSlot

data class HomeUiState(
    val enabled: Boolean = false,
    val provider: MailProvider = MailProvider.GMAIL,
    val totalSent: Int = 0,
    val todaySent: Int = 0,
    /** Live system battery percentage; -1 when the platform reports nothing. */
    val batteryLevel: Int = -1,
    val logs: List<ForwardLog> = emptyList(),
    val availableSlots: List<SimSlot> = emptyList(),
    /** Effective selection after intersecting the stored ids with the active slots. */
    val selectedSubscriptionIds: Set<Int> = emptySet(),
    val smsGranted: Boolean = false,
    val phoneGranted: Boolean = false,
    val batteryExempt: Boolean = false,
    val notificationFallback: Boolean = false,
    val notificationAccessGranted: Boolean = false,
    val configComplete: Boolean = false,
) {
    val allReady: Boolean
        get() = smsGranted &&
            phoneGranted &&
            batteryExempt &&
            (!notificationFallback || notificationAccessGranted) &&
            configComplete
}

data class HomeEffect(val text: String)

package com.yiaobang.kuri.ui.logs

import com.yiaobang.kuri.data.ForwardLog

data class LogsUiState(
    val logs: List<ForwardLog> = emptyList(),
)

/** One-time snackbar event, consumed once by the Route composable. */
data class LogsEffect(val text: String)

package com.yiaobang.kuri.data

enum class ForwardStatus { PENDING, SENT, FAILED }

data class ForwardLog(
    val id: String,
    val sender: String,
    val simLabel: String,
    val body: String,
    val matchedKeyword: String?,
    val receivedAt: Long,
    val status: ForwardStatus = ForwardStatus.PENDING,
    val error: String? = null,
    /**
     * Compact slot token for the mail subject (`SIM1` / `eSIM`). Empty when the
     * platform exposed no slot, so the subject stays a bare device name.
     */
    val slotToken: String = "",
)

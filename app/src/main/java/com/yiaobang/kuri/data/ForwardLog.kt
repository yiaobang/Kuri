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
)

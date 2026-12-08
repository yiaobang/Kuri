package com.yiaobang.kuri.util

import android.content.Context
import com.yiaobang.kuri.R
import kotlin.math.max

/** Relative "x minutes ago" wording for the recent-forward list. */
object RelativeTime {

    fun format(context: Context, timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val elapsed = max(0L, now - timestamp)
        val minutes = elapsed / MINUTE_MS
        return when {
            minutes < 1 -> context.getString(R.string.time_just_now)
            minutes < 60 -> context.getString(R.string.time_minutes_ago, minutes.toInt())
            minutes < 60 * 24 -> context.getString(R.string.time_hours_ago, (minutes / 60).toInt())
            else -> context.getString(R.string.time_days_ago, (minutes / (60 * 24)).toInt())
        }
    }

    private const val MINUTE_MS = 60_000L
}

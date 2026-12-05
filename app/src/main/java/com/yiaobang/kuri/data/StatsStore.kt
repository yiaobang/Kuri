package com.yiaobang.kuri.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

data class ForwardStats(val total: Int = 0, val today: Int = 0)

/** Tiny org.json counter for the dashboard; no database involved. */
class StatsStore(context: Context) {

    private val file = File(context.applicationContext.filesDir, FILE_NAME)
    private val lock = Any()

    fun snapshot(): ForwardStats = synchronized(lock) {
        val data = readLocked()
        val day = data.optLong(KEY_DAY, -1L)
        val today = if (day == LocalDate.now().toEpochDay()) data.optInt(KEY_TODAY, 0) else 0
        ForwardStats(total = data.optInt(KEY_TOTAL, 0), today = today)
    }

    fun recordSent() = synchronized(lock) {
        val data = readLocked()
        val now = LocalDate.now().toEpochDay()
        val today = if (data.optLong(KEY_DAY, -1L) == now) data.optInt(KEY_TODAY, 0) + 1 else 1
        data.put(KEY_DAY, now)
        data.put(KEY_TODAY, today)
        data.put(KEY_TOTAL, data.optInt(KEY_TOTAL, 0) + 1)
        writeLocked(data)
    }

    private fun readLocked(): JSONObject {
        if (!file.exists()) return JSONObject()
        return runCatching { JSONObject(file.readText(Charsets.UTF_8)) }.getOrDefault(JSONObject())
    }

    private fun writeLocked(data: JSONObject) {
        val temp = File(file.parentFile, "$FILE_NAME.tmp")
        temp.writeText(data.toString(), Charsets.UTF_8)
        if (file.exists() && !file.delete()) temp.delete() else temp.renameTo(file)
    }

    private companion object {
        const val FILE_NAME = "forward_stats.json"
        const val KEY_TOTAL = "total"
        const val KEY_TODAY = "today"
        const val KEY_DAY = "day"
    }
}

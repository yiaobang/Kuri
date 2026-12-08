package com.yiaobang.kuri.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Rolling json log: newest first, at most 30 entries, no database and no JSON library. */
class LogStore(context: Context) {

    private val file = File(context.applicationContext.filesDir, FILE_NAME)
    private val lock = Any()

    fun list(): List<ForwardLog> = synchronized(lock) { readLocked() }

    fun find(id: String): ForwardLog? = synchronized(lock) { readLocked().firstOrNull { it.id == id } }

    fun add(log: ForwardLog) = synchronized(lock) {
        val all = readLocked().toMutableList()
        all.removeAll { it.id == log.id }
        all.add(0, log)
        writeLocked(all.take(MAX_ENTRIES))
    }

    fun update(id: String, status: ForwardStatus, error: String?) = synchronized(lock) {
        val all = readLocked().map { entry ->
            if (entry.id == id) entry.copy(status = status, error = error) else entry
        }
        writeLocked(all.take(MAX_ENTRIES))
    }

    fun clear() = synchronized(lock) { writeLocked(emptyList()) }

    private fun readLocked(): List<ForwardLog> {
        if (!file.exists()) return emptyList()
        val result = mutableListOf<ForwardLog>()
        try {
            val array = JSONArray(file.readText(Charsets.UTF_8))
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("id")
                if (id.isBlank()) continue
                result += ForwardLog(
                    id = id,
                    sender = item.optString("sender"),
                    simLabel = item.optString("simLabel"),
                    body = item.optString("body"),
                    matchedKeyword = item.optString("matchedKeyword").ifBlank { null },
                    receivedAt = item.optLong("receivedAt"),
                    status = runCatching { ForwardStatus.valueOf(item.optString("status")) }
                        .getOrDefault(ForwardStatus.PENDING),
                    error = item.optString("error").ifBlank { null },
                    slotToken = item.optString("slotToken"),
                )
            }
        } catch (_: Exception) {
            // Corrupt log file: keep whatever could be parsed.
        }
        return result.take(MAX_ENTRIES)
    }

    private fun writeLocked(logs: List<ForwardLog>) {
        val array = JSONArray()
        logs.forEach { log ->
            array.put(
                JSONObject()
                    .put("id", log.id)
                    .put("sender", log.sender)
                    .put("simLabel", log.simLabel)
                    .put("body", log.body)
                    .put("matchedKeyword", log.matchedKeyword.orEmpty())
                    .put("receivedAt", log.receivedAt)
                    .put("status", log.status.name)
                    .put("error", log.error.orEmpty())
                    .put("slotToken", log.slotToken)
            )
        }
        val temp = File(file.parentFile, "$FILE_NAME.tmp")
        temp.writeText(array.toString(), Charsets.UTF_8)
        if (file.exists() && !file.delete()) temp.delete() else temp.renameTo(file)
    }

    private companion object {
        const val FILE_NAME = "forward_logs.json"
        const val MAX_ENTRIES = 30
    }
}

package com.yiaobang.kuri.data

import android.content.Context
import com.yiaobang.kuri.sms.KeywordMatcher
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * Last 10 enqueue fingerprints with timestamps. Persisted so a process restart
 * does not break the 60-second carrier / notification deduplication window.
 */
class DedupStore(context: Context) {

    private val file = File(context.applicationContext.filesDir, FILE_NAME)
    private val lock = Any()

    /** Returns true when the same fingerprint was seen within [WINDOW_MS]. */
    fun isDuplicate(fingerprint: String, now: Long = System.currentTimeMillis()): Boolean =
        synchronized(lock) { readLocked().any { it.first == fingerprint && now - it.second < WINDOW_MS } }

    fun remember(fingerprint: String, now: Long = System.currentTimeMillis()) = synchronized(lock) {
        val entries = readLocked().toMutableList()
        entries.removeAll { it.first == fingerprint }
        entries.add(0, fingerprint to now)
        writeLocked(entries.take(MAX_ENTRIES))
    }

    fun fingerprint(sender: String, body: String): String {
        val stripped = if (sender.isNotBlank() && body.startsWith("$sender: ")) {
            body.removePrefix("$sender: ")
        } else {
            body
        }
        val normalized = KeywordMatcher.normalize(stripped).trim()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun readLocked(): List<Pair<String, Long>> {
        if (!file.exists()) return emptyList()
        val result = mutableListOf<Pair<String, Long>>()
        try {
            val array = JSONArray(file.readText(Charsets.UTF_8))
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val hash = item.optString("hash")
                if (hash.isNotBlank()) result += hash to item.optLong("at")
            }
        } catch (_: Exception) {
            // Corrupt dedup file: treat as no recent fingerprints.
        }
        return result.take(MAX_ENTRIES)
    }

    private fun writeLocked(entries: List<Pair<String, Long>>) {
        val array = JSONArray()
        entries.forEach { (hash, at) -> array.put(JSONObject().put("hash", hash).put("at", at)) }
        val temp = File(file.parentFile, "$FILE_NAME.tmp")
        temp.writeText(array.toString(), Charsets.UTF_8)
        if (!temp.renameTo(file)) temp.delete()
    }

    private companion object {
        const val FILE_NAME = "recent_fingerprints.json"
        const val MAX_ENTRIES = 10
        const val WINDOW_MS = 60_000L
    }
}

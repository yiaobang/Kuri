package com.yiaobang.kuri.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore

/**
 * Keystore-backed preferences. Credentials never leave this store in plain text
 * and are never written to logcat. No DataStore / Room / annotation processors.
 */
class SettingsStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = openEncryptedPrefs()

    @Suppress("DEPRECATION")
    private fun openEncryptedPrefs(): SharedPreferences {
        return try {
            createEncryptedPrefs(buildMasterKey())
        } catch (_: Exception) {
            // A lost or corrupted keystore entry makes the file unreadable; reset
            // both the preference file and the master key rather than crash.
            appContext.deleteSharedPreferences(FILE_NAME)
            runCatching {
                val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                if (keyStore.containsAlias(MasterKey.DEFAULT_MASTER_KEY_ALIAS)) {
                    keyStore.deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                }
            }
            createEncryptedPrefs(buildMasterKey())
        }
    }

    @Suppress("DEPRECATION")
    private fun buildMasterKey(): MasterKey = MasterKey.Builder(appContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    @Suppress("DEPRECATION")
    private fun createEncryptedPrefs(masterKey: MasterKey): SharedPreferences =
        EncryptedSharedPreferences.create(
            appContext,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )

    fun load(): Settings = Settings(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        provider = runCatching {
            MailProvider.valueOf(prefs.getString(KEY_PROVIDER, MailProvider.GMAIL.name).orEmpty())
        }.getOrDefault(MailProvider.GMAIL),
        senderEmail = prefs.getString(KEY_SENDER, "").orEmpty(),
        appPassword = prefs.getString(KEY_PASSWORD, "").orEmpty(),
        recipients = parseRecipients(prefs.getString(KEY_RECIPIENTS, "").orEmpty()),
        keywords = if (prefs.contains(KEY_KEYWORDS)) {
            parseKeywords(prefs.getString(KEY_KEYWORDS, "[]").orEmpty())
        } else {
            Settings.DEFAULT_KEYWORDS
        },
        forwardAll = prefs.getBoolean(KEY_FORWARD_ALL, false),
        selectedSubscriptionIds = if (prefs.contains(KEY_SELECTED_SLOTS)) {
            parseSelectedSlots(prefs.getString(KEY_SELECTED_SLOTS, "").orEmpty())
        } else {
            null
        },
        notificationFallback = prefs.getBoolean(KEY_NOTIFICATION_FALLBACK, false),
        lowBatteryAlert = prefs.getBoolean(KEY_LOW_BATTERY, true),
        lowBatteryPercent = clampPercent(
            prefs.getInt(KEY_LOW_BATTERY_PERCENT, Settings.DEFAULT_LOW_BATTERY_PERCENT)
        ),
        mailSubjectMode = runCatching {
            MailSubjectMode.valueOf(
                prefs.getString(KEY_MAIL_SUBJECT_MODE, MailSubjectMode.DEVICE_MODEL.name).orEmpty()
            )
        }.getOrDefault(MailSubjectMode.DEVICE_MODEL),
        customMailSubject = prefs.getString(KEY_CUSTOM_MAIL_SUBJECT, "").orEmpty(),
    )

    fun save(settings: Settings) {
        prefs.edit {
            putBoolean(KEY_ENABLED, settings.enabled)
            putString(KEY_PROVIDER, settings.provider.name)
            putString(KEY_SENDER, settings.senderEmail.trim())
            putString(KEY_PASSWORD, settings.appPassword.replace(Regex("\\s+"), ""))
            putString(KEY_RECIPIENTS, settings.recipients.joinToString("\n"))
            putString(KEY_KEYWORDS, encodeKeywords(settings.keywords))
            putBoolean(KEY_FORWARD_ALL, settings.forwardAll)
            // A null selection must remove the key so "never configured"
            // keeps meaning "monitor every available slot".
            val selected = settings.selectedSubscriptionIds
            if (selected == null) {
                remove(KEY_SELECTED_SLOTS)
            } else {
                putString(KEY_SELECTED_SLOTS, selected.joinToString(","))
            }
            putBoolean(KEY_NOTIFICATION_FALLBACK, settings.notificationFallback)
            putBoolean(KEY_LOW_BATTERY, settings.lowBatteryAlert)
            putInt(KEY_LOW_BATTERY_PERCENT, clampPercent(settings.lowBatteryPercent))
            putString(KEY_MAIL_SUBJECT_MODE, settings.mailSubjectMode.name)
            putString(KEY_CUSTOM_MAIL_SUBJECT, settings.customMailSubject.trim())
        }
    }

    /** Slider steps in 5%; guard against out-of-range values from older builds. */
    private fun clampPercent(value: Int): Int = value
        .coerceAtLeast(Settings.MIN_LOW_BATTERY_PERCENT)
        .coerceAtMost(Settings.MAX_LOW_BATTERY_PERCENT)

    fun lastBatteryAlertAt(): Long = prefs.getLong(KEY_LAST_BATTERY_ALERT, 0L)

    fun markBatteryAlert(timestamp: Long) {
        prefs.edit { putLong(KEY_LAST_BATTERY_ALERT, timestamp) }
    }

    private fun parseRecipients(raw: String): List<String> = raw
        .split(Regex("[,\\n;]"))
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.contains('@') }
        .distinct()

    /** Stored as a comma-separated id list; blank payload means "all slots". */
    private fun parseSelectedSlots(raw: String): Set<Int> = raw
        .split(',')
        .mapNotNull { it.trim().toIntOrNull() }
        .toSet()

    private fun encodeKeywords(keywords: List<Keyword>): String {
        val array = JSONArray()
        keywords.forEach { keyword ->
            array.put(
                JSONObject()
                    .put("id", keyword.id)
                    .put("text", keyword.text)
                    .put("enabled", keyword.enabled)
            )
        }
        return array.toString()
    }

    private fun parseKeywords(raw: String): List<Keyword> {
        val result = mutableListOf<Keyword>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val text = item.optString("text")
                if (text.isBlank()) continue
                result += Keyword(
                    id = item.optString("id").ifBlank { "keyword_$i" },
                    text = text,
                    enabled = item.optBoolean("enabled", true),
                )
            }
        } catch (_: Exception) {
            // Corrupt payload: fall back to whatever was parsed before the error.
        }
        return result
    }

    private companion object {
        const val FILE_NAME = "kuri_secure_preferences"
        const val KEY_ENABLED = "enabled"
        const val KEY_PROVIDER = "mail_provider"
        const val KEY_SENDER = "sender_email"
        const val KEY_PASSWORD = "app_password"
        const val KEY_RECIPIENTS = "recipients"
        const val KEY_KEYWORDS = "keywords"
        const val KEY_FORWARD_ALL = "forward_all"
        const val KEY_SELECTED_SLOTS = "selected_subscription_ids"
        const val KEY_NOTIFICATION_FALLBACK = "notification_fallback"
        const val KEY_LOW_BATTERY = "low_battery_alert"
        const val KEY_LOW_BATTERY_PERCENT = "low_battery_percent"
        const val KEY_MAIL_SUBJECT_MODE = "mail_subject_mode"
        const val KEY_CUSTOM_MAIL_SUBJECT = "custom_mail_subject"
        const val KEY_LAST_BATTERY_ALERT = "last_battery_alert_at"
    }
}

package com.yiaobang.kuri.ui.settings

import androidx.annotation.StringRes
import com.yiaobang.kuri.R

/**
 * Top-level entries of the settings center. The ordinal + 1 is used as the
 * saved page index so the back stack survives process recreation without
 * introducing a navigation dependency.
 */
enum class SettingsSection(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
) {
    MAIL(R.string.section_mail_title, R.string.section_mail_desc),
    SMS(R.string.section_sms_title, R.string.section_sms_desc),
    SYSTEM(R.string.section_system_title, R.string.section_system_desc),
    APPEARANCE(R.string.section_appearance_title, R.string.section_appearance_desc);

    companion object {
        fun fromPage(page: Int): SettingsSection? = entries.getOrNull(page - 1)

        fun pageOf(section: SettingsSection): Int = section.ordinal + 1
    }
}

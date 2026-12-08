package com.yiaobang.kuri.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionManager
import androidx.core.content.ContextCompat

/**
 * Single read-only source of the active SIM / eSIM list, reusing the same
 * [SubscriptionManager] identification the slot labels already relied on.
 */
object SimSlotRepository {

    /** Empty when READ_PHONE_STATE is missing or the platform hides the list. */
    fun activeSlots(context: Context): List<SimSlot> {
        if (!permitted(context)) return emptyList()
        return runCatching {
            val manager = context.getSystemService(SubscriptionManager::class.java)
                ?: return emptyList()
            manager.activeSubscriptionInfoList.orEmpty().map { info ->
                SimSlot(
                    subscriptionId = info.subscriptionId,
                    slotIndex = info.simSlotIndex,
                    // isEmbedded only exists from API 28 onwards.
                    isEmbedded = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && info.isEmbedded,
                    carrierName = info.carrierName?.toString().orEmpty().trim(),
                    displayName = info.displayName?.toString().orEmpty().trim(),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun activeSubscriptionIds(context: Context): Set<Int> =
        activeSlots(context).map { it.subscriptionId }.toSet()

    private fun permitted(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
}

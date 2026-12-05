package com.yiaobang.kuri.sms

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.yiaobang.kuri.R
import android.telephony.SubscriptionManager

/** Resolves [SIM 1] / [SIM 2] / [eSIM] labels from broadcast extras and subscription info. */
object SimIdResolver {

    fun resolve(context: Context, intent: Intent): String {
        var subscriptionId = intent.getIntExtra(EXTRA_SUBSCRIPTION, -1)
        if (subscriptionId == -1) subscriptionId = intent.getIntExtra(LEGACY_SUBSCRIPTION, -1)

        var slotIndex = intent.getIntExtra(EXTRA_SLOT, -1)
        if (slotIndex == -1) slotIndex = intent.getIntExtra("slot", -1)
        if (slotIndex == -1) slotIndex = intent.getIntExtra("simSlot", -1)

        val permitted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED

        if (permitted && subscriptionId != -1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val manager = context.getSystemService(SubscriptionManager::class.java)
                val info = manager?.getActiveSubscriptionInfo(subscriptionId)
                if (info != null) {
                    if (info.isEmbedded) return context.getString(R.string.sim_esim)
                    if (info.simSlotIndex >= 0) {
                        return context.getString(R.string.sim_slot, info.simSlotIndex + 1)
                    }
                }
            } catch (_: SecurityException) {
                // Fall through to the slot index carried by the broadcast.
            }
        }

        if (slotIndex >= 0) return context.getString(R.string.sim_slot, slotIndex + 1)
        return context.getString(R.string.sim_unknown)
    }

    private const val EXTRA_SUBSCRIPTION = "android.telephony.extra.SUBSCRIPTION_INDEX"
    private const val LEGACY_SUBSCRIPTION = "subscription"
    private const val EXTRA_SLOT = "android.telephony.extra.SLOT_INDEX"
}

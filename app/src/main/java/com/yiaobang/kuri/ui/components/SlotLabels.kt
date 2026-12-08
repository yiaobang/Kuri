package com.yiaobang.kuri.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yiaobang.kuri.R
import com.yiaobang.kuri.sms.SimSlot

/** Short slot label used in subtitles and summaries, e.g. `SIM 1` / `eSIM`. */
@Composable
fun slotShortLabel(slot: SimSlot): String = when {
    slot.isEmbedded -> stringResource(R.string.slot_chip_esim_plain)
    slot.slotIndex >= 0 -> stringResource(R.string.slot_chip_sim_plain, slot.slotIndex + 1)
    else -> stringResource(R.string.sim_unknown)
}

/** Full chip label including the carrier name when the platform exposes one. */
@Composable
fun slotChipLabel(slot: SimSlot): String {
    val carrier = slot.carrierName.ifBlank { slot.displayName }
    return when {
        slot.isEmbedded && carrier.isNotBlank() -> stringResource(R.string.slot_chip_esim, carrier)
        slot.isEmbedded -> stringResource(R.string.slot_chip_esim_plain)
        slot.slotIndex >= 0 && carrier.isNotBlank() ->
            stringResource(R.string.slot_chip_sim, slot.slotIndex + 1, carrier)
        slot.slotIndex >= 0 -> stringResource(R.string.slot_chip_sim_plain, slot.slotIndex + 1)
        else -> stringResource(R.string.sim_unknown)
    }
}

/** Joins labels with the locale-aware list separator. */
@Composable
fun joinLabels(labels: List<String>): String =
    labels.joinToString(stringResource(R.string.list_separator))

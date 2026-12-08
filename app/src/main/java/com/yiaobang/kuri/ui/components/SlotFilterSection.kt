package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.sms.SimSlot
import com.yiaobang.kuri.sms.SlotFilter

/**
 * Multi-select capsule group for the monitored SIM / eSIM slots. It forms an
 * AND relation with the keyword rules; the caller rejects the toggle that
 * would empty the selection.
 */
@Composable
fun SlotFilterSection(
    slots: List<SimSlot>,
    selectedIds: Set<Int>,
    modifier: Modifier = Modifier,
    onToggle: (Int) -> Unit,
) {
    val available = slots.map { it.subscriptionId }.toSet()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.slot_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = stringResource(R.string.slot_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

        if (slots.isEmpty()) {
            Text(
                text = stringResource(R.string.slot_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            slots.forEach { slot ->
                FilterChip(
                    selected = slot.subscriptionId in selectedIds,
                    onClick = { onToggle(slot.subscriptionId) },
                    label = { Text(slotChipLabel(slot)) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (SlotFilter.isAllSelected(selectedIds, available)) {
                stringResource(R.string.settings_slots_all)
            } else {
                stringResource(R.string.slot_summary_count, selectedIds.size, available.size)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

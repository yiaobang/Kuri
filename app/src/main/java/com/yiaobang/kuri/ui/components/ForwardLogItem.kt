package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ForwardLogItem(
    log: ForwardLog,
    modifier: Modifier = Modifier,
    onRetry: (ForwardLog) -> Unit,
) {
    val formatPattern = stringResource(R.string.date_time_pattern)
    val formatter = remember(formatPattern) {
        DateTimeFormatter.ofPattern(formatPattern, Locale.getDefault())
    }
    val time = remember(log.receivedAt, formatter) {
        formatter.format(Instant.ofEpochMilli(log.receivedAt).atZone(ZoneId.systemDefault()))
    }
    val statusLabel = stringResource(
        when (log.status) {
            ForwardStatus.PENDING -> R.string.log_status_pending
            ForwardStatus.SENT -> R.string.log_status_sent
            ForwardStatus.FAILED -> R.string.log_status_failed
        }
    )
    val keywordLabel = log.matchedKeyword ?: stringResource(R.string.log_keyword_none)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${stringResource(R.string.log_sender_label)}: ${log.sender}",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
            )
            StatusPill(
                text = statusLabel,
                tone = when (log.status) {
                    ForwardStatus.SENT -> StatusPillTone.Positive
                    ForwardStatus.PENDING -> StatusPillTone.Warning
                    ForwardStatus.FAILED -> StatusPillTone.Warning
                },
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${stringResource(R.string.log_sim_label)}: ${log.simLabel}    " +
                "${stringResource(R.string.log_time_label)}: $time",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "${stringResource(R.string.log_keyword)}: $keywordLabel",
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(8.dp))
        Text(text = log.body, style = MaterialTheme.typography.bodyMedium)
        if (log.status == ForwardStatus.FAILED && log.error != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${stringResource(R.string.log_error)}: ${log.error}",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (log.status != ForwardStatus.SENT) {
            TextButton(onClick = { onRetry(log) }) {
                Text(stringResource(R.string.log_retry))
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        )
    }
}

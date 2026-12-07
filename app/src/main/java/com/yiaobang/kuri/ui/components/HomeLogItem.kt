package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import com.yiaobang.kuri.ui.theme.KuriTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeLogItem(
    log: ForwardLog,
    modifier: Modifier = Modifier,
    onRetry: (ForwardLog) -> Unit,
) {
    val pattern = stringResource(R.string.date_time_pattern)
    val formatter = remember(pattern) { DateTimeFormatter.ofPattern(pattern, Locale.getDefault()) }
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
    val statusColor = when (log.status) {
        ForwardStatus.SENT -> KuriTheme.colors.success
        ForwardStatus.PENDING -> KuriTheme.colors.warning
        ForwardStatus.FAILED -> MaterialTheme.colorScheme.error
    }

    KuriCard(modifier = modifier, contentPadding = 20.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stringResource(R.string.log_sender_label)}: ${log.sender}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = log.body,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = time,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                // Compact capsule: much lighter than an AssistChip, leaves room
                // for the message body on narrow screens.
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = log.simLabel,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                )
                if (log.status != ForwardStatus.SENT) {
                    TextButton(onClick = { onRetry(log) }) {
                        Text(stringResource(R.string.log_retry))
                    }
                }
            }
        }
    }
}

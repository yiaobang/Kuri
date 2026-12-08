package com.yiaobang.kuri.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import com.yiaobang.kuri.sms.SmsCodeExtractor
import com.yiaobang.kuri.ui.theme.KuriTheme
import com.yiaobang.kuri.util.RelativeTime

/**
 * Flat, card-free forwarding record: source capsule, extracted code or
 * headline, relative time, delivery mark and a single-line body digest,
 * separated from its neighbours by a hairline only.
 */
@Composable
fun HomeLogItem(
    log: ForwardLog,
    modifier: Modifier = Modifier,
    onRetry: (ForwardLog) -> Unit,
) {
    val context = LocalContext.current
    val relativeTime = remember(log.receivedAt) {
        RelativeTime.format(context, log.receivedAt)
    }
    val code = remember(log.body) { SmsCodeExtractor.extractCode(log.body) }
    val headline = remember(log.body, log.sender, code) {
        if (code != null) null else SmsCodeExtractor.headline(log.body, log.sender)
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
                text = log.sender,
                tone = StatusPillTone.Neutral,
                // Shrinks instead of pushing the timestamp off screen.
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = relativeTime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (code != null) {
                    stringResource(R.string.home_log_code, code)
                } else {
                    headline.orEmpty()
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(6.dp)
                    .background(statusColor, CircleShape),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = log.body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (log.status != ForwardStatus.SENT) {
            TextButton(
                onClick = { onRetry(log) },
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.log_retry),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        )
    }
}

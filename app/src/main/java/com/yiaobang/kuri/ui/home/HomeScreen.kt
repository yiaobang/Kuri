package com.yiaobang.kuri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.ui.components.HomeLogItem
import com.yiaobang.kuri.ui.components.SectionHeading
import com.yiaobang.kuri.ui.components.StatusPill
import com.yiaobang.kuri.ui.components.StatusPillTone
import com.yiaobang.kuri.ui.theme.KuriTheme
import com.yiaobang.kuri.ui.theme.StatisticNumbers

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenMailService: () -> Unit = {},
    onOpenSystem: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.refresh()
        viewModel.effects.collect { effect -> snackbarHostState.showSnackbar(effect.text) }
    }
    HomeScreen(
        uiState = uiState,
        modifier = modifier,
        onEnabledChange = viewModel::onEnabledChange,
        onRetry = viewModel::retry,
        onClear = viewModel::clearLogs,
        onRequestSmsPermission = onRequestSmsPermission,
        onRequestPhonePermission = onRequestPhonePermission,
        onOpenBatterySettings = onOpenBatterySettings,
        onOpenMailService = onOpenMailService,
        onOpenSystem = onOpenSystem,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onEnabledChange: (Boolean) -> Unit = {},
    onRetry: (ForwardLog) -> Unit = {},
    onClear: () -> Unit = {},
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenMailService: () -> Unit = {},
    onOpenSystem: () -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                CoreOverviewSection(
                    uiState = uiState,
                    onEnabledChange = onEnabledChange,
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onOpenMailService = onOpenMailService,
                    onOpenSystem = onOpenSystem,
                )
            }
            item { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)) }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_recent),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (uiState.logs.isNotEmpty()) {
                        TextButton(onClick = onClear) {
                            Text(stringResource(R.string.log_clear))
                        }
                    }
                }
            }
            if (uiState.logs.isEmpty()) {
                item { EmptyForwardState() }
            } else {
                items(items = uiState.logs, key = { it.id }) { log ->
                    HomeLogItem(log = log, onRetry = onRetry)
                }
            }
        }
    }
}

@Composable
private fun CoreOverviewSection(
    uiState: HomeUiState,
    onEnabledChange: (Boolean) -> Unit,
    onRequestSmsPermission: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenMailService: () -> Unit,
    onOpenSystem: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= 560.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                ForwardingStatusSection(
                    enabled = uiState.enabled,
                    provider = uiState.provider,
                    totalSent = uiState.totalSent,
                    todaySent = uiState.todaySent,
                    onEnabledChange = onEnabledChange,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                )
                EnvironmentStatusSection(
                    uiState = uiState,
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onOpenMailService = onOpenMailService,
                    onOpenSystem = onOpenSystem,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                ForwardingStatusSection(
                    enabled = uiState.enabled,
                    provider = uiState.provider,
                    totalSent = uiState.totalSent,
                    todaySent = uiState.todaySent,
                    onEnabledChange = onEnabledChange,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    modifier = Modifier.padding(vertical = 14.dp),
                )
                EnvironmentStatusSection(
                    uiState = uiState,
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onOpenMailService = onOpenMailService,
                    onOpenSystem = onOpenSystem,
                )
            }
        }
    }
}

@Composable
private fun ForwardingStatusSection(
    enabled: Boolean,
    provider: MailProvider,
    totalSent: Int,
    todaySent: Int,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 4.dp)) {
        SectionHeading(
            text = stringResource(R.string.home_forward_status_title),
            icon = Icons.Outlined.Email,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (enabled) R.string.home_status_running
                        else R.string.home_status_paused,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "${stringResource(R.string.home_channel_label)}: ${providerLabel(provider)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = enabled, onCheckedChange = onEnabledChange)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatValue(
                label = stringResource(R.string.home_total),
                value = totalSent.toString(),
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .width(1.dp)
                    .height(42.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            )
            StatValue(
                label = stringResource(R.string.home_today),
                value = todaySent.toString(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StatValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = StatisticNumbers,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EnvironmentStatusSection(
    uiState: HomeUiState,
    onRequestSmsPermission: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenMailService: () -> Unit,
    onOpenSystem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 4.dp)) {
        SectionHeading(
            text = stringResource(R.string.status_title),
            icon = Icons.Outlined.CheckCircle,
        )
        Spacer(Modifier.height(6.dp))
        CompactStatusRow(
            label = stringResource(R.string.status_sms_permission_short),
            ok = uiState.smsGranted,
            actionLabel = stringResource(R.string.status_grant),
            onAction = onRequestSmsPermission,
            onOpen = onOpenSystem,
        )
        CompactStatusRow(
            label = stringResource(R.string.status_sim_slot_short),
            ok = uiState.simSlotReady,
            onOpen = onOpenSystem,
        )
        CompactStatusRow(
            label = stringResource(R.string.status_battery_short),
            ok = uiState.batteryExempt,
            actionLabel = stringResource(R.string.status_open_settings),
            onAction = onOpenBatterySettings,
            onOpen = onOpenSystem,
        )
        CompactStatusRow(
            label = stringResource(R.string.status_mail_short),
            ok = uiState.configComplete,
            onOpen = onOpenMailService,
        )
    }
}

@Composable
private fun CompactStatusRow(
    label: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onOpen: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
            contentDescription = null,
            tint = if (ok) {
                KuriTheme.colors.success
            } else {
                KuriTheme.colors.warning
            },
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        StatusPill(
            text = stringResource(if (ok) R.string.status_ok else R.string.status_missing),
            tone = if (ok) StatusPillTone.Positive else StatusPillTone.Warning,
        )
        if (!ok && actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun EmptyForwardState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_empty_state),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
            modifier = Modifier.size(72.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_empty_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun providerLabel(provider: MailProvider): String = stringResource(
    when (provider) {
        MailProvider.GMAIL -> R.string.provider_gmail
        MailProvider.QQ -> R.string.provider_qq
        MailProvider.NETEASE -> R.string.provider_163
    }
)

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    KuriTheme {
        HomeScreen(
            uiState = HomeUiState(
                enabled = true,
                totalSent = 128,
                todaySent = 7,
                smsGranted = true,
                phoneGranted = true,
                batteryExempt = true,
                configComplete = true,
            ),
        )
    }
}

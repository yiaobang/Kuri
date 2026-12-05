package com.yiaobang.kuri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import com.yiaobang.kuri.ui.components.KuriCard
import com.yiaobang.kuri.ui.components.StatusRow
import com.yiaobang.kuri.ui.theme.KuriTheme

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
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
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            ServiceControlCard(
                enabled = uiState.enabled,
                provider = uiState.provider,
                totalSent = uiState.totalSent,
                todaySent = uiState.todaySent,
                onEnabledChange = onEnabledChange,
            )

            Spacer(Modifier.height(12.dp))
            EnvironmentStatus(
                uiState = uiState,
                onRequestSmsPermission = onRequestSmsPermission,
                onRequestPhonePermission = onRequestPhonePermission,
                onOpenBatterySettings = onOpenBatterySettings,
            )

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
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
            Spacer(Modifier.height(4.dp))

            if (uiState.logs.isEmpty()) {
                EmptyForwardState()
            } else {
                uiState.logs.forEach { log ->
                    key(log.id) {
                        HomeLogItem(log = log, onRetry = onRetry)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceControlCard(
    enabled: Boolean,
    provider: MailProvider,
    totalSent: Int,
    todaySent: Int,
    modifier: Modifier = Modifier,
    onEnabledChange: (Boolean) -> Unit,
) {
    val badgeBackground = if (enabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeForeground = if (enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    KuriCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(badgeBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(
                        if (enabled) R.drawable.ic_play else R.drawable.ic_pause
                    ),
                    contentDescription = null,
                    tint = badgeForeground,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (enabled) R.string.home_status_running else R.string.home_status_paused
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${stringResource(R.string.home_channel_label)}: ${providerLabel(provider)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = enabled, onCheckedChange = onEnabledChange)
        }

        Spacer(Modifier.height(16.dp))
        Row {
            StatValue(stringResource(R.string.home_total), totalSent.toString(), Modifier.weight(1f))
            StatValue(stringResource(R.string.home_today), todaySent.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EnvironmentStatus(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onRequestSmsPermission: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
) {
    if (uiState.allReady) {
        KuriCard(modifier = modifier, contentPadding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.home_env_ready),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        return
    }

    KuriCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.status_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        StatusRow(
            label = stringResource(R.string.status_sms_permission),
            ok = uiState.smsGranted,
            actionLabel = stringResource(R.string.status_grant),
            onAction = onRequestSmsPermission,
        )
        StatusRow(
            label = stringResource(R.string.status_phone_permission),
            ok = uiState.phoneGranted,
            actionLabel = stringResource(R.string.status_grant),
            onAction = onRequestPhonePermission,
        )
        StatusRow(
            label = stringResource(R.string.status_battery),
            ok = uiState.batteryExempt,
            actionLabel = stringResource(R.string.status_open_settings),
            onAction = onOpenBatterySettings,
        )
        StatusRow(
            label = stringResource(R.string.status_config),
            ok = uiState.configComplete,
        )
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
            tint = androidx.compose.ui.graphics.Color.Unspecified,
            modifier = Modifier.size(120.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.titleMedium,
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

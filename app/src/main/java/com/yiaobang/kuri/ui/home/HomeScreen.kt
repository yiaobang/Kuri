package com.yiaobang.kuri.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.yiaobang.kuri.ui.theme.IceAccent
import com.yiaobang.kuri.ui.theme.IceHairlineBorder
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
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ServiceControlCard(
                    enabled = uiState.enabled,
                    provider = uiState.provider,
                    totalSent = uiState.totalSent,
                    todaySent = uiState.todaySent,
                    onEnabledChange = onEnabledChange,
                )
            }
            item {
                EnvironmentStatus(
                    uiState = uiState,
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                )
            }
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
private fun ServiceControlCard(
    enabled: Boolean,
    provider: MailProvider,
    totalSent: Int,
    todaySent: Int,
    modifier: Modifier = Modifier,
    onEnabledChange: (Boolean) -> Unit,
) {
    // Running: ice-blue → deep-teal gradient. Paused: soft cool gray-blue.
    val containerBrush = if (enabled) {
        Brush.linearGradient(listOf(IceAccent, Color(0xFF0E7490)))
    } else {
        null
    }
    val containerColor = if (enabled) {
        Color.Transparent
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (enabled) {
        Color(0xFF062033)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val badgeBackground = if (enabled) {
        Color.White.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val badgeForeground = if (enabled) {
        Color(0xFF0E7490)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    KuriCard(
        modifier = modifier,
        containerColor = containerColor,
        containerBrush = containerBrush,
        contentColor = contentColor,
        borderColor = IceHairlineBorder,
    ) {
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
                    color = contentColor.copy(alpha = 0.75f),
                )
            }
            Switch(checked = enabled, onCheckedChange = onEnabledChange)
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (enabled) Color.White.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatValue(
                label = stringResource(R.string.home_total),
                value = totalSent.toString(),
                modifier = Modifier.weight(1f),
                contentColor = contentColor,
            )
            Spacer(
                Modifier
                    .width(1.dp)
                    .height(44.dp)
                    .background(IceHairlineBorder),
            )
            StatValue(
                label = stringResource(R.string.home_today),
                value = todaySent.toString(),
                modifier = Modifier.weight(1f),
                contentColor = contentColor,
            )
        }
    }
}

@Composable
private fun StatValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    contentColor: Color,
) {
    Column(
        modifier = modifier.padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = StatisticNumbers,
            color = contentColor,
        )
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
        KuriCard(
            modifier = modifier,
            contentPadding = 12.dp,
            containerColor = KuriTheme.colors.successContainer,
            contentColor = KuriTheme.colors.onSuccessContainer,
            borderColor = KuriTheme.colors.success.copy(alpha = 0.35f),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = KuriTheme.colors.success,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.home_env_ready_short),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuriTheme.colors.onSuccessContainer,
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
            .padding(vertical = 40.dp),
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

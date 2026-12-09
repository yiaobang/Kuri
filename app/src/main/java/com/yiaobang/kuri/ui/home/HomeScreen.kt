package com.yiaobang.kuri.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.sms.SlotFilter
import com.yiaobang.kuri.ui.components.HomeLogItem
import com.yiaobang.kuri.ui.components.joinLabels
import com.yiaobang.kuri.ui.components.slotShortLabel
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
    onOpenNotificationListenerSettings: () -> Unit = {},
    onOpenMailService: () -> Unit = {},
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
        onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
        onOpenMailService = onOpenMailService,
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
    onOpenNotificationListenerSettings: () -> Unit = {},
    onOpenMailService: () -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        ) {
            item {
                HeroStatusSection(
                    uiState = uiState,
                    onEnabledChange = onEnabledChange,
                )
            }
            item { HairlineDivider() }
            item { MetricsRow(uiState = uiState) }
            item { HairlineDivider() }
            item {
                EnvironmentCheckSection(
                    uiState = uiState,
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                    onOpenMailService = onOpenMailService,
                )
            }
            item { HairlineDivider() }
            item {
                RecentHeader(count = uiState.logs.size, onClear = onClear)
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

/* -------------------------------------------------------------------------- */
/* Layer 1: hero status                                                       */
/* -------------------------------------------------------------------------- */

@Composable
private fun HeroStatusSection(
    uiState: HomeUiState,
    onEnabledChange: (Boolean) -> Unit,
) {
    val slotScope = slotScopeText(uiState)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KuriCatAvatar(awake = uiState.enabled)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        if (uiState.enabled) R.string.home_status_running
                        else R.string.home_status_paused,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                // Always-present pale status dot: bright ice-blue / teal while
                // the gateway runs, muted grey-blue while it is paused.
                Box(
                    Modifier
                        .size(7.dp)
                        .background(
                            if (uiState.enabled) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            CircleShape,
                        ),
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(
                    R.string.home_hero_subtitle,
                    providerLabel(uiState.provider),
                    slotScope,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = uiState.enabled, onCheckedChange = onEnabledChange)
    }
}

/**
 * Kuri avatar rendered in its original vector colors: white cheeks, light-blue
 * inner ears and the deep cyan-blue outline all come from the drawable itself.
 * Image is used on purpose — Icon would apply a single tint and flatten the
 * whole illustration into a monochrome silhouette.
 */
@Composable
private fun KuriCatAvatar(awake: Boolean, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(
            if (awake) R.drawable.ic_kuri_awake else R.drawable.ic_kuri_asleep,
        ),
        contentDescription = null,
        modifier = modifier.size(56.dp),
    )
}

@Composable
private fun slotScopeText(uiState: HomeUiState): String {
    val available = uiState.availableSlots.map { it.subscriptionId }.toSet()
    if (available.isEmpty() || SlotFilter.isAllSelected(uiState.selectedSubscriptionIds, available)) {
        return stringResource(R.string.home_slots_all)
    }
    val labels = uiState.availableSlots
        .filter { it.subscriptionId in uiState.selectedSubscriptionIds }
        .map { slotShortLabel(it) }
    return stringResource(R.string.home_slots_some, joinLabels(labels))
}

/* -------------------------------------------------------------------------- */
/* Layer 2: three-column metrics                                              */
/* -------------------------------------------------------------------------- */

@Composable
private fun MetricsRow(uiState: HomeUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatValue(
            label = stringResource(R.string.home_today),
            value = uiState.todaySent.toString(),
            modifier = Modifier.weight(1f),
        )
        VerticalHairline()
        StatValue(
            label = stringResource(R.string.home_total),
            value = uiState.totalSent.toString(),
            modifier = Modifier.weight(1f),
        )
        VerticalHairline()
        StatValue(
            label = stringResource(R.string.home_battery),
            value = if (uiState.batteryLevel >= 0) {
                stringResource(R.string.battery_percent_value, uiState.batteryLevel)
            } else {
                "-"
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = StatisticNumbers,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/* -------------------------------------------------------------------------- */
/* Layer 3: one-line environment summary                                      */
/* -------------------------------------------------------------------------- */

/**
 * The whole environment check collapses into a single flat row so the first
 * screen belongs to the recent-forward list. The row itself is the toggle:
 * tapping anywhere on it (or on the trailing text button) expands the original
 * per-item details in place, and tapping again folds them back.
 */
@Composable
private fun EnvironmentCheckSection(
    uiState: HomeUiState,
    onRequestSmsPermission: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
    onOpenMailService: () -> Unit,
) {
    // Always starts folded — even when something is missing. The summary line
    // already names what is pending, so nothing forces the details open.
    var expanded by rememberSaveable { mutableStateOf(false) }
    val pending = pendingLabels(uiState)

    Column {
        EnvironmentSummaryRow(
            allReady = pending.isEmpty(),
            pending = pending,
            expanded = expanded,
            onToggle = { expanded = !expanded },
        )

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)) {
                CheckRow(
                    label = stringResource(R.string.status_sms_permission_short),
                    ok = uiState.smsGranted,
                    actionLabel = stringResource(R.string.status_grant),
                    onAction = onRequestSmsPermission,
                )
                HairlineDivider()
                if (uiState.notificationFallback) {
                    CheckRow(
                        label = stringResource(R.string.fallback_permission_label),
                        ok = uiState.notificationAccessGranted,
                        actionLabel = stringResource(R.string.status_open_settings),
                        onAction = onOpenNotificationListenerSettings,
                    )
                    HairlineDivider()
                }
                CheckRow(
                    label = stringResource(R.string.status_phone_permission),
                    ok = uiState.phoneGranted,
                    actionLabel = stringResource(R.string.status_grant),
                    onAction = onRequestPhonePermission,
                )
                HairlineDivider()
                if (uiState.notificationFallback) {
                    CheckRow(
                        label = stringResource(R.string.fallback_permission_label),
                        ok = uiState.notificationAccessGranted,
                        actionLabel = stringResource(R.string.status_open_settings),
                        onAction = onOpenNotificationListenerSettings,
                    )
                    HairlineDivider()
                }
                CheckRow(
                    label = stringResource(R.string.status_battery_short),
                    ok = uiState.batteryExempt,
                    actionLabel = stringResource(R.string.status_open_settings),
                    onAction = onOpenBatterySettings,
                )
                HairlineDivider()
                if (uiState.notificationFallback) {
                    CheckRow(
                        label = stringResource(R.string.fallback_permission_label),
                        ok = uiState.notificationAccessGranted,
                        actionLabel = stringResource(R.string.status_open_settings),
                        onAction = onOpenNotificationListenerSettings,
                    )
                    HairlineDivider()
                }
                CheckRow(
                    label = stringResource(R.string.status_mail_short),
                    ok = uiState.configComplete,
                    // Not a system permission: this jumps straight to the mail
                    // forwarding subpage, so it reads as an edit action and
                    // stays reachable even when the config is already complete.
                    actionLabel = stringResource(R.string.config_edit),
                    onAction = onOpenMailService,
                    alwaysShowAction = true,
                )
            }
        }
    }
}

/** Names of everything still missing, in the order the details list them. */
@Composable
private fun pendingLabels(uiState: HomeUiState): List<String> {
    val labels = mutableListOf<String>()
    if (!uiState.smsGranted) labels += stringResource(R.string.home_env_pending_sms)
    if (!uiState.phoneGranted) labels += stringResource(R.string.home_env_pending_phone)
    if (!uiState.batteryExempt) labels += stringResource(R.string.home_env_pending_battery)
    if (uiState.notificationFallback && !uiState.notificationAccessGranted) {
        labels += stringResource(R.string.home_env_pending_notification)
    }
    if (!uiState.configComplete) labels += stringResource(R.string.home_env_pending_mail)
    return labels
}

@Composable
private fun EnvironmentSummaryRow(
    allReady: Boolean,
    pending: List<String>,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        label = "envSummaryArrow",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (allReady) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
            contentDescription = null,
            tint = if (allReady) KuriTheme.colors.success else KuriTheme.colors.warning,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = if (allReady) {
                stringResource(R.string.home_env_all_ready)
            } else {
                stringResource(
                    R.string.home_env_pending_summary,
                    pending.size,
                    joinLabels(pending),
                )
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        // Lightweight text button: no filled container, no ripple bounds of its
        // own — the whole row is the touch target.
        Text(
            text = stringResource(
                when {
                    expanded -> R.string.home_env_collapse
                    allReady -> R.string.home_env_detail
                    else -> R.string.home_env_handle
                },
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(16.dp)
                .rotate(arrowRotation),
        )
    }
}

@Composable
private fun CheckRow(
    label: String,
    ok: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    alwaysShowAction: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
            contentDescription = null,
            tint = if (ok) KuriTheme.colors.success else KuriTheme.colors.warning,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (ok) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.weight(1f),
        )
        if (!ok || alwaysShowAction) {
            // Highlighted action button for every entry that still needs work,
            // plus the mail row, which stays editable even when already set up.
            TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelMedium)
            }
        } else {
            Text(
                text = stringResource(R.string.status_ok),
                style = MaterialTheme.typography.labelSmall,
                color = KuriTheme.colors.success,
            )
        }
    }
}

/* -------------------------------------------------------------------------- */
/* Recent forwards                                                            */
/* -------------------------------------------------------------------------- */

@Composable
private fun RecentHeader(count: Int, onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_recent_count, count),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (count > 0) {
            TextButton(onClick = onClear) {
                Text(
                    text = stringResource(R.string.log_clear),
                    style = MaterialTheme.typography.labelMedium,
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
            .padding(vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_empty_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/* -------------------------------------------------------------------------- */
/* Shared flat primitives                                                     */
/* -------------------------------------------------------------------------- */

@Composable
private fun HairlineDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        modifier = modifier,
    )
}

@Composable
private fun VerticalHairline() {
    Box(
        Modifier
            .width(1.dp)
            .height(40.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    )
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
                totalSent = 42,
                todaySent = 3,
                batteryLevel = 84,
                smsGranted = true,
                phoneGranted = true,
                batteryExempt = true,
                configComplete = true,
            ),
        )
    }
}

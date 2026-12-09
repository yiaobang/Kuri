package com.yiaobang.kuri.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.BuildConfig
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.data.MailSubjectMode
import com.yiaobang.kuri.data.Settings
import com.yiaobang.kuri.data.ThemeMode
import com.yiaobang.kuri.sms.SlotFilter
import com.yiaobang.kuri.ui.components.KeywordSection
import com.yiaobang.kuri.ui.components.KuriTextField
import com.yiaobang.kuri.ui.components.PasswordObfuscation
import com.yiaobang.kuri.ui.components.SectionHeading
import com.yiaobang.kuri.ui.components.SlotFilterSection
import com.yiaobang.kuri.ui.components.StatusPill
import com.yiaobang.kuri.ui.components.StatusPillTone
import com.yiaobang.kuri.ui.components.StatusRow
import com.yiaobang.kuri.ui.components.joinLabels
import com.yiaobang.kuri.ui.components.slotShortLabel
import com.yiaobang.kuri.ui.theme.KuriTheme as AppTheme
import com.yiaobang.kuri.util.LocaleManager

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    section: SettingsSection? = null,
    smsGranted: Boolean = false,
    phoneGranted: Boolean = false,
    batteryExempt: Boolean = false,
    notificationAccessGranted: Boolean = false,
    onOpenSection: (SettingsSection) -> Unit = {},
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenNotificationListenerSettings: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect -> snackbarHostState.showSnackbar(effect.text) }
    }
    // The slot list is live platform state: re-read it whenever the page that
    // edits it becomes visible, so a card pulled out in the meantime is dropped.
    LaunchedEffect(section) {
        if (section == SettingsSection.SMS) viewModel.refreshSlots()
    }

    if (section == null) {
        SettingsHomeScreen(
            uiState = uiState,
            modifier = modifier,
            onOpenSection = onOpenSection,
        )
        return
    }

    SettingsDetailScreen(
        section = section,
        uiState = uiState,
        modifier = modifier,
        smsGranted = smsGranted,
        phoneGranted = phoneGranted,
        batteryExempt = batteryExempt,
        notificationAccessGranted = notificationAccessGranted,
        onProviderChange = viewModel::onProviderChange,
        onSenderChange = viewModel::onSenderChange,
        onPasswordChange = viewModel::onPasswordChange,
        onRecipientsChange = viewModel::onRecipientsChange,
        onForwardAllChange = viewModel::onForwardAllChange,
        onToggleKeyword = viewModel::onToggleKeyword,
        onRemoveKeyword = viewModel::onRemoveKeyword,
        onAddKeyword = viewModel::onAddKeyword,
        onToggleSlot = viewModel::onToggleSlot,
        onNotificationFallbackChange = viewModel::onNotificationFallbackChange,
        onLowBatteryChange = viewModel::onLowBatteryChange,
        onLowBatteryPercentChange = viewModel::onLowBatteryPercentChange,
        onLowBatteryPercentChangeFinished = viewModel::onLowBatteryPercentChangeFinished,
        onSendLowBatteryTest = viewModel::sendLowBatteryTest,
        onMailSubjectModeChange = viewModel::onMailSubjectModeChange,
        onCustomMailSubjectChange = viewModel::onCustomMailSubjectChange,
        onThemeModeChange = viewModel::onThemeModeChange,
        onLanguageChange = viewModel::onLanguageChange,
        onPasswordVisibilityChange = viewModel::onPasswordVisibilityChange,
        onUseSenderAsRecipient = viewModel::onUseSenderAsRecipient,
        onSave = viewModel::save,
        onSendTest = viewModel::sendTest,
        onRequestSmsPermission = onRequestSmsPermission,
        onRequestPhonePermission = onRequestPhonePermission,
        onOpenBatterySettings = onOpenBatterySettings,
        onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
    )
}

/* -------------------------------------------------------------------------- */
/* Settings home: flat, card-free list                                        */
/* -------------------------------------------------------------------------- */

@Composable
private fun SettingsHomeScreen(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onOpenSection: (SettingsSection) -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 56.dp),
        ) {
            val sections = SettingsSection.entries
            sections.forEachIndexed { index, section ->
                SectionEntryRow(
                    section = section,
                    uiState = uiState,
                    onClick = { onOpenSection(section) },
                )
                if (index < sections.lastIndex) ThinDivider()
            }
        }
        Text(
            text = stringResource(
                R.string.settings_footer,
                BuildConfig.VERSION_NAME,
                stringResource(R.string.settings_open_source_value),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
        )
    }
}

@Composable
private fun SectionEntryRow(
    section: SettingsSection,
    uiState: SettingsUiState,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = sectionIcon(section),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(section.titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = sectionSubtitle(section, uiState),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // Two lines so the longest dynamic subtitle
                // ("通知监听已开启 · 低于 15% 邮件告警") is never clipped.
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        SectionTrailing(section = section, uiState = uiState)
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SectionTrailing(section: SettingsSection, uiState: SettingsUiState) {
    when (section) {
        SettingsSection.MAIL -> StatusPill(
            text = stringResource(
                if (uiState.configComplete) R.string.settings_status_configured
                else R.string.settings_status_not_configured,
            ),
            tone = if (uiState.configComplete) StatusPillTone.Positive else StatusPillTone.Warning,
        )

        SettingsSection.SMS -> StatusPill(
            text = if (uiState.forwardAll) {
                stringResource(R.string.settings_status_forward_all)
            } else {
                stringResource(R.string.settings_status_rules, uiState.keywords.count { it.enabled })
            },
            tone = StatusPillTone.Neutral,
        )

        SettingsSection.SYSTEM -> StatusPill(
            text = stringResource(
                if (uiState.notificationFallback || uiState.lowBatteryAlert) {
                    R.string.settings_status_enabled
                } else {
                    R.string.settings_status_disabled
                },
            ),
            tone = if (uiState.notificationFallback || uiState.lowBatteryAlert) {
                StatusPillTone.Positive
            } else {
                StatusPillTone.Warning
            },
        )

        // Appearance shows the plain theme name instead of a capsule.
        SettingsSection.APPEARANCE -> Text(
            text = themeLabel(uiState.themeMode),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun sectionSubtitle(section: SettingsSection, uiState: SettingsUiState): String =
    when (section) {
        SettingsSection.MAIL -> if (uiState.configComplete) {
            stringResource(
                R.string.settings_mail_subtitle_connected,
                providerName(uiState.provider),
                maskEmail(uiState.senderEmail),
            )
        } else {
            stringResource(R.string.settings_mail_subtitle_missing)
        }

        SettingsSection.SMS -> {
            val scope = slotScopeText(uiState)
            if (uiState.forwardAll) {
                stringResource(R.string.settings_sms_subtitle_all, scope)
            } else {
                stringResource(
                    R.string.settings_sms_subtitle_rules,
                    scope,
                    uiState.keywords.count { it.enabled },
                )
            }
        }

        SettingsSection.SYSTEM -> stringResource(
            R.string.settings_system_subtitle,
            stringResource(
                if (uiState.notificationFallback) R.string.settings_fallback_on
                else R.string.settings_fallback_off,
            ),
            uiState.lowBatteryPercent,
        )

        SettingsSection.APPEARANCE -> stringResource(
            R.string.settings_appearance_subtitle,
            themeLabel(uiState.themeMode),
            languageLabel(uiState.languageTag),
        )
    }

/** "全部卡槽" or the joined labels of the currently selected slots. */
@Composable
private fun slotScopeText(uiState: SettingsUiState): String {
    val available = uiState.availableSlots.map { it.subscriptionId }.toSet()
    if (available.isEmpty() || SlotFilter.isAllSelected(uiState.selectedSubscriptionIds, available)) {
        return stringResource(R.string.settings_slots_all)
    }
    val labels = uiState.availableSlots
        .filter { it.subscriptionId in uiState.selectedSubscriptionIds }
        .map { slotShortLabel(it) }
    return joinLabels(labels)
}

@Composable
private fun themeLabel(mode: ThemeMode): String = stringResource(
    when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_follow_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
)

@Composable
private fun languageLabel(tag: String): String {
    // The subtitle should name the language actually in use, so an empty tag
    // (no in-app override) is resolved against the system locale first.
    val effective = tag.ifBlank { LocaleManager.effectiveTag() }
    return stringResource(
        when {
            effective.startsWith("zh") -> R.string.language_zh
            effective.startsWith("ja") -> R.string.language_ja
            effective.startsWith("en") -> R.string.language_en
            else -> R.string.language_follow_system
        }
    )
}

@Composable
private fun sectionIcon(section: SettingsSection): ImageVector = when (section) {
    SettingsSection.MAIL -> Icons.Outlined.MailOutline
    SettingsSection.SMS -> Icons.AutoMirrored.Outlined.List
    SettingsSection.SYSTEM -> Icons.Outlined.Notifications
    SettingsSection.APPEARANCE -> Icons.Outlined.Settings
}

/* -------------------------------------------------------------------------- */
/* Detail subpages                                                            */
/* -------------------------------------------------------------------------- */

@Composable
private fun SettingsDetailScreen(
    section: SettingsSection,
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    smsGranted: Boolean,
    phoneGranted: Boolean,
    batteryExempt: Boolean,
    notificationAccessGranted: Boolean,
    onProviderChange: (MailProvider) -> Unit,
    onSenderChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRecipientsChange: (String) -> Unit,
    onForwardAllChange: (Boolean) -> Unit,
    onToggleKeyword: (String) -> Unit,
    onRemoveKeyword: (String) -> Unit,
    onAddKeyword: (String) -> Unit,
    onToggleSlot: (Int) -> Unit,
    onNotificationFallbackChange: (Boolean) -> Unit,
    onLowBatteryChange: (Boolean) -> Unit,
    onLowBatteryPercentChange: (Int) -> Unit,
    onLowBatteryPercentChangeFinished: () -> Unit,
    onSendLowBatteryTest: () -> Unit,
    onMailSubjectModeChange: (MailSubjectMode) -> Unit,
    onCustomMailSubjectChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onPasswordVisibilityChange: () -> Unit,
    onUseSenderAsRecipient: () -> Unit,
    onSave: () -> Unit,
    onSendTest: () -> Unit,
    onRequestSmsPermission: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                // The bottom navigation bar is hidden on a subpage, so the
                // content owns the system navigation inset itself.
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Each branch is wrapped in its own Column so the outer spacing only
            // separates sections, never the rows inside a section.
            when (section) {
                SettingsSection.MAIL -> Column {
                    MailServiceScreen(
                        uiState = uiState,
                        onProviderChange = onProviderChange,
                        onSenderChange = onSenderChange,
                        onPasswordChange = onPasswordChange,
                        onRecipientsChange = onRecipientsChange,
                        onMailSubjectModeChange = onMailSubjectModeChange,
                        onCustomMailSubjectChange = onCustomMailSubjectChange,
                        onPasswordVisibilityChange = onPasswordVisibilityChange,
                        onUseSenderAsRecipient = onUseSenderAsRecipient,
                        onSave = onSave,
                        onSendTest = onSendTest,
                    )
                }

                SettingsSection.SMS -> Column {
                    SlotFilterSection(
                        slots = uiState.availableSlots,
                        selectedIds = uiState.selectedSubscriptionIds,
                        onToggle = onToggleSlot,
                    )
                    ThinDivider(modifier = Modifier.padding(vertical = 16.dp))
                    KeywordSection(
                        keywords = uiState.keywords,
                        forwardAll = uiState.forwardAll,
                        onToggleForwardAll = onForwardAllChange,
                        onToggleKeyword = onToggleKeyword,
                        onRemoveKeyword = onRemoveKeyword,
                        onAddKeyword = onAddKeyword,
                    )
                }

                SettingsSection.SYSTEM -> Column {
                    NotificationsSection(
                        uiState = uiState,
                        smsGranted = smsGranted,
                        phoneGranted = phoneGranted,
                        batteryExempt = batteryExempt,
                        notificationAccessGranted = notificationAccessGranted,
                        onNotificationFallbackChange = onNotificationFallbackChange,
                        onLowBatteryChange = onLowBatteryChange,
                        onLowBatteryPercentChange = onLowBatteryPercentChange,
                        onLowBatteryPercentChangeFinished = onLowBatteryPercentChangeFinished,
                        onSendLowBatteryTest = onSendLowBatteryTest,
                        onRequestSmsPermission = onRequestSmsPermission,
                        onRequestPhonePermission = onRequestPhonePermission,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                    )
                }

                SettingsSection.APPEARANCE -> Column {
                    AppearanceSettingsSection(
                        themeMode = uiState.themeMode,
                        languageTag = uiState.languageTag,
                        onThemeModeChange = onThemeModeChange,
                        onLanguageChange = onLanguageChange,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MailServiceScreen(
    uiState: SettingsUiState,
    onProviderChange: (MailProvider) -> Unit,
    onSenderChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRecipientsChange: (String) -> Unit,
    onMailSubjectModeChange: (MailSubjectMode) -> Unit,
    onCustomMailSubjectChange: (String) -> Unit,
    onPasswordVisibilityChange: () -> Unit,
    onUseSenderAsRecipient: () -> Unit,
    onSave: () -> Unit,
    onSendTest: () -> Unit,
) {
    var showSmtpSheet by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SmtpSummaryRow(uiState = uiState, onClick = { showSmtpSheet = true })
        ThinDivider()
        MailSubjectSection(
            mode = uiState.mailSubjectMode,
            customSubject = uiState.customMailSubject,
            onModeChange = onMailSubjectModeChange,
            onCustomSubjectChange = onCustomMailSubjectChange,
        )
    }

    if (showSmtpSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSmtpSheet = false },
            sheetState = rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                // skipPartiallyExpanded equivalent: only Hidden and Expanded anchors.
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
        ) {
            SmtpSheetContent(
                uiState = uiState,
                onProviderChange = onProviderChange,
                onSenderChange = onSenderChange,
                onPasswordChange = onPasswordChange,
                onRecipientsChange = onRecipientsChange,
                onPasswordVisibilityChange = onPasswordVisibilityChange,
                onUseSenderAsRecipient = onUseSenderAsRecipient,
                onSave = {
                    onSave()
                    showSmtpSheet = false
                },
                onSendTest = onSendTest,
            )
        }
    }
}

@Composable
private fun NotificationsSection(
    uiState: SettingsUiState,
    smsGranted: Boolean,
    phoneGranted: Boolean,
    batteryExempt: Boolean,
    notificationAccessGranted: Boolean,
    onNotificationFallbackChange: (Boolean) -> Unit,
    onLowBatteryChange: (Boolean) -> Unit,
    onLowBatteryPercentChange: (Int) -> Unit,
    onLowBatteryPercentChangeFinished: () -> Unit,
    onSendLowBatteryTest: () -> Unit,
    onRequestSmsPermission: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationListenerSettings: () -> Unit,
) {
    SectionHeading(
        text = stringResource(R.string.fallback_title),
        icon = Icons.Outlined.Notifications,
    )
    Spacer(Modifier.height(8.dp))
    ToggleRow(
        title = stringResource(R.string.fallback_switch),
        subtitle = stringResource(R.string.fallback_subtitle),
        checked = uiState.notificationFallback,
        onCheckedChange = onNotificationFallbackChange,
    )
    AnimatedVisibility(
        visible = uiState.notificationFallback,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        StatusRow(
            label = stringResource(R.string.fallback_permission_label),
            ok = notificationAccessGranted,
            actionLabel = stringResource(R.string.status_open_settings),
            onAction = onOpenNotificationListenerSettings,
        )
    }
    ThinDivider(modifier = Modifier.padding(vertical = 14.dp))

    SectionHeading(
        text = stringResource(R.string.battery_title),
        icon = Icons.Outlined.Warning,
    )
    Spacer(Modifier.height(8.dp))
    ToggleRow(
        title = stringResource(R.string.battery_switch, uiState.lowBatteryPercent),
        subtitle = stringResource(R.string.battery_subtitle),
        checked = uiState.lowBatteryAlert,
        onCheckedChange = onLowBatteryChange,
    )
    AnimatedVisibility(
        visible = uiState.lowBatteryAlert,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Column {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val activeTrack = MaterialTheme.colorScheme.primary
                val inactiveTrack = MaterialTheme.colorScheme.outlineVariant
                val sliderState = rememberSliderState(
                    value = uiState.lowBatteryPercent.toFloat(),
                    steps = SLIDER_STEP_COUNT,
                    trackRange = Settings.MIN_LOW_BATTERY_PERCENT.toFloat()..
                        Settings.MAX_LOW_BATTERY_PERCENT.toFloat(),
                )
                Slider(
                    state = sliderState,
                    // The state-based Slider does NOT write the dragged value back
                    // into `state` when an onValueChange callback is supplied — it
                    // only notifies. Without this assignment the remembered state
                    // keeps its initial value and the thumb never moves.
                    onValueChange = { value ->
                        sliderState.value = value
                        onLowBatteryPercentChange(percentageFromSlider(value))
                    },
                    onValueChangeFinished = onLowBatteryPercentChangeFinished,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                        activeTickColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    // A compact round thumb reads better than the tall M3 bar here.
                    thumb = {
                        Box(
                            Modifier
                                .size(18.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                        )
                    },
                    // Flat, gap-free track: the stock M3 track leaves a wide gap
                    // before the thumb, which reads like a second, stray handle.
                    track = { state ->
                        val min = Settings.MIN_LOW_BATTERY_PERCENT.toFloat()
                        val max = Settings.MAX_LOW_BATTERY_PERCENT.toFloat()
                        val fraction = ((state.value - min) / (max - min)).coerceIn(0f, 1f)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .drawBehind {
                                    val thickness = 5.dp.toPx()
                                    val top = (size.height - thickness) / 2f
                                    val radius = CornerRadius(thickness / 2f)
                                    drawRoundRect(
                                        color = inactiveTrack,
                                        topLeft = Offset(0f, top),
                                        size = Size(size.width, thickness),
                                        cornerRadius = radius,
                                    )
                                    drawRoundRect(
                                        color = activeTrack,
                                        topLeft = Offset(0f, top),
                                        size = Size(size.width * fraction, thickness),
                                        cornerRadius = radius,
                                    )
                                },
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.battery_percent_value, uiState.lowBatteryPercent),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onSendLowBatteryTest,
                enabled = !uiState.isTesting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.battery_test_button))
            }
        }
    }
    ThinDivider(modifier = Modifier.padding(vertical = 14.dp))

    SectionHeading(
        text = stringResource(R.string.system_permissions_title),
        icon = Icons.Outlined.Settings,
    )
    Spacer(Modifier.height(4.dp))
    StatusRow(
        label = stringResource(R.string.status_sms_permission),
        ok = smsGranted,
        actionLabel = stringResource(R.string.status_grant),
        onAction = onRequestSmsPermission,
    )
    ThinDivider()
    StatusRow(
        label = stringResource(R.string.status_phone_permission),
        ok = phoneGranted,
        actionLabel = stringResource(R.string.status_grant),
        onAction = onRequestPhonePermission,
    )
    ThinDivider()
    StatusRow(
        label = stringResource(R.string.status_battery),
        ok = batteryExempt,
        actionLabel = stringResource(R.string.status_open_settings),
        onAction = onOpenBatterySettings,
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** 10..50 in 5% increments: 7 intermediate ticks between the two endpoints. */
private const val SLIDER_STEP_COUNT = 7

/** Snap the raw slider value to the nearest 5% tick inside the allowed range. */
private fun percentageFromSlider(value: Float): Int =
    ((Math.round(value / 5f) * 5))
        .coerceAtLeast(Settings.MIN_LOW_BATTERY_PERCENT)
        .coerceAtMost(Settings.MAX_LOW_BATTERY_PERCENT)

@Composable
private fun MailSubjectSection(
    mode: MailSubjectMode,
    customSubject: String,
    modifier: Modifier = Modifier,
    onModeChange: (MailSubjectMode) -> Unit,
    onCustomSubjectChange: (String) -> Unit,
) {
    val options = listOf(
        MailSubjectMode.DEVICE_MODEL to stringResource(R.string.subject_device_name),
        MailSubjectMode.CUSTOM to stringResource(R.string.subject_custom),
    )
    val currentLabel = options.first { it.first == mode }.second

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeading(
            text = stringResource(R.string.subject_title),
            icon = Icons.Outlined.Email,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.subject_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ThinDivider(modifier = Modifier.padding(vertical = 12.dp))
        ValueSelectorRow(
            label = stringResource(R.string.subject_mode_label),
            currentValue = currentLabel,
            options = options,
            onSelect = onModeChange,
        )
        AnimatedVisibility(
            visible = mode == MailSubjectMode.CUSTOM,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                KuriTextField(
                    value = customSubject,
                    onValueChange = onCustomSubjectChange,
                    label = { Text(stringResource(R.string.subject_custom_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceSettingsSection(
    themeMode: ThemeMode,
    languageTag: String,
    modifier: Modifier = Modifier,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
) {
    val themeOptions = listOf(
        ThemeMode.SYSTEM to stringResource(R.string.theme_follow_system),
        ThemeMode.LIGHT to stringResource(R.string.theme_light),
        ThemeMode.DARK to stringResource(R.string.theme_dark),
    )
    val languageOptions = listOf(
        "" to stringResource(R.string.language_follow_system),
        "zh-CN" to stringResource(R.string.language_zh),
        "ja" to stringResource(R.string.language_ja),
        "en" to stringResource(R.string.language_en),
    )

    Column(modifier = modifier.fillMaxWidth()) {
        ValueSelectorRow(
            label = stringResource(R.string.theme_title),
            currentValue = themeLabel(themeMode),
            options = themeOptions,
            onSelect = onThemeModeChange,
        )
        ThinDivider(modifier = Modifier.padding(vertical = 12.dp))
        ValueSelectorRow(
            label = stringResource(R.string.language_title),
            currentValue = languageLabel(languageTag),
            options = languageOptions,
            onSelect = onLanguageChange,
        )
    }
}

@Composable
private fun <T> ValueSelectorRow(
    label: String,
    currentValue: String,
    options: List<Pair<T, String>>,
    modifier: Modifier = Modifier,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f),
        )
        Box {
            Row(
                modifier = Modifier
                    .clickable { expanded = true }
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = currentValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { (value, text) ->
                    DropdownMenuItem(
                        text = { Text(text) },
                        onClick = {
                            onSelect(value)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SmtpSummaryRow(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.MailOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.config_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(3.dp))
            if (uiState.configComplete) {
                Text(
                    text = maskEmail(uiState.senderEmail),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.config_recipient_count,
                        recipientCount(uiState.recipientsText),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = stringResource(R.string.config_not_configured),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(
            text = stringResource(
                if (uiState.configComplete) R.string.settings_status_configured
                else R.string.settings_status_not_configured,
            ),
            tone = if (uiState.configComplete) StatusPillTone.Positive else StatusPillTone.Warning,
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Presentation-only masking; never persisted or sent anywhere. */
private fun maskEmail(email: String): String {
    val value = email.trim()
    val at = value.indexOf('@')
    if (at <= 0) return value
    val name = value.substring(0, at)
    val visible = name.take(2)
    return "$visible***${value.substring(at)}"
}

/** Presentation-only count of recipient addresses in the draft text. */
private fun recipientCount(text: String): Int =
    text.split(Regex("[,\\n;]")).count { it.contains('@') }

@Composable
private fun SmtpSheetContent(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onProviderChange: (MailProvider) -> Unit,
    onSenderChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRecipientsChange: (String) -> Unit,
    onPasswordVisibilityChange: () -> Unit,
    onUseSenderAsRecipient: () -> Unit,
    onSave: () -> Unit,
    onSendTest: () -> Unit,
) {
    val providers = MailProvider.entries.toList()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
    ) {
        Text(
            text = stringResource(R.string.config_title),
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.config_provider_label),
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            providers.forEach { provider ->
                FilterChip(
                    selected = provider == uiState.provider,
                    onClick = { onProviderChange(provider) },
                    label = { Text(providerName(provider)) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        KuriTextField(
            value = uiState.senderEmail,
            onValueChange = onSenderChange,
            label = { Text(stringResource(R.string.config_sender_label)) },
            placeholder = { Text(stringResource(R.string.config_sender_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        KuriTextField(
            value = uiState.appPassword,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.config_password_label)) },
            placeholder = { Text(stringResource(R.string.config_password_placeholder)) },
            singleLine = true,
            outputTransformation = if (uiState.passwordVisible) null else PasswordObfuscation,
            trailingIcon = {
                IconButton(onClick = onPasswordVisibilityChange) {
                    Icon(
                        painter = painterResource(
                            if (uiState.passwordVisible) R.drawable.ic_visibility_off
                            else R.drawable.ic_visibility,
                        ),
                        contentDescription = stringResource(R.string.cd_visibility),
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            supportingText = {
                Column {
                    Text(
                        text = stringResource(R.string.config_app_password_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.config_password_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        KuriTextField(
            value = uiState.recipientsText,
            onValueChange = onRecipientsChange,
            label = { Text(stringResource(R.string.config_recipients_label)) },
            placeholder = { Text(stringResource(R.string.config_recipients_placeholder)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = onUseSenderAsRecipient) {
            Text(stringResource(R.string.config_recipient_same_as_sender))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onSave, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.config_save))
            }
            Spacer(Modifier.size(8.dp))
            OutlinedButton(
                onClick = onSendTest,
                enabled = uiState.configComplete && !uiState.isTesting,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    if (uiState.isTesting) stringResource(R.string.config_testing)
                    else stringResource(R.string.config_test_mail),
                )
            }
        }
    }
}

@Composable
private fun ThinDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        modifier = modifier,
    )
}

@Composable
private fun providerName(provider: MailProvider): String = stringResource(
    when (provider) {
        MailProvider.GMAIL -> R.string.provider_gmail
        MailProvider.QQ -> R.string.provider_qq
        MailProvider.NETEASE -> R.string.provider_163
    }
)

@Preview(showBackground = true)
@Composable
private fun SettingsHomeScreenPreview() {
    AppTheme {
        SettingsHomeScreen(
            uiState = SettingsUiState(
                enabled = true,
                senderEmail = "sender@gmail.com",
                recipientsText = "me@example.com",
                keywords = Settings.DEFAULT_KEYWORDS,
                configComplete = true,
            ),
            onOpenSection = {},
        )
    }
}

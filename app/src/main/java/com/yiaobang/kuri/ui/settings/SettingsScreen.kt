package com.yiaobang.kuri.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.data.Settings
import com.yiaobang.kuri.data.ThemeMode
import com.yiaobang.kuri.ui.components.KuriCard
import com.yiaobang.kuri.ui.components.KuriTextField
import com.yiaobang.kuri.ui.components.KeywordSection
import com.yiaobang.kuri.ui.components.PasswordObfuscation
import com.yiaobang.kuri.ui.theme.IceHairlineBorder
import com.yiaobang.kuri.ui.theme.KuriTheme as AppTheme

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect -> snackbarHostState.showSnackbar(effect.text) }
    }
    SettingsScreen(
        uiState = uiState,
        modifier = modifier,
        onProviderChange = viewModel::onProviderChange,
        onSenderChange = viewModel::onSenderChange,
        onPasswordChange = viewModel::onPasswordChange,
        onRecipientsChange = viewModel::onRecipientsChange,
        onForwardAllChange = viewModel::onForwardAllChange,
        onToggleKeyword = viewModel::onToggleKeyword,
        onRemoveKeyword = viewModel::onRemoveKeyword,
        onAddKeyword = viewModel::onAddKeyword,
        onNotificationFallbackChange = viewModel::onNotificationFallbackChange,
        onLowBatteryChange = viewModel::onLowBatteryChange,
        onLowBatteryPercentChange = viewModel::onLowBatteryPercentChange,
        onLowBatteryPercentChangeFinished = viewModel::onLowBatteryPercentChangeFinished,
        onSendLowBatteryTest = viewModel::sendLowBatteryTest,
        onThemeModeChange = viewModel::onThemeModeChange,
        onLanguageChange = viewModel::onLanguageChange,
        onPasswordVisibilityChange = viewModel::onPasswordVisibilityChange,
        onUseSenderAsRecipient = viewModel::onUseSenderAsRecipient,
        onSave = viewModel::save,
        onSendTest = viewModel::sendTest,
    )
}

// rememberBottomSheetState (used below) is still experimental.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onProviderChange: (MailProvider) -> Unit = {},
    onSenderChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onRecipientsChange: (String) -> Unit = {},
    onForwardAllChange: (Boolean) -> Unit = {},
    onToggleKeyword: (String) -> Unit = {},
    onRemoveKeyword: (String) -> Unit = {},
    onAddKeyword: (String) -> Unit = {},
    onNotificationFallbackChange: (Boolean) -> Unit = {},
    onLowBatteryChange: (Boolean) -> Unit = {},
    onLowBatteryPercentChange: (Int) -> Unit = {},
    onLowBatteryPercentChangeFinished: () -> Unit = {},
    onSendLowBatteryTest: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onLanguageChange: (String) -> Unit = {},
    onPasswordVisibilityChange: () -> Unit = {},
    onUseSenderAsRecipient: () -> Unit = {},
    onSave: () -> Unit = {},
    onSendTest: () -> Unit = {},
) {
    var showSmtpSheet by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SmtpSummaryCard(
                uiState = uiState,
                onClick = { showSmtpSheet = true },
            )

            Spacer(Modifier.height(16.dp))
            KeywordSection(
                keywords = uiState.keywords,
                forwardAll = uiState.forwardAll,
                onToggleForwardAll = onForwardAllChange,
                onToggleKeyword = onToggleKeyword,
                onRemoveKeyword = onRemoveKeyword,
                onAddKeyword = onAddKeyword,
            )

            Spacer(Modifier.height(16.dp))
            SafeguardsCard(
                notificationFallback = uiState.notificationFallback,
                lowBatteryAlert = uiState.lowBatteryAlert,
                lowBatteryPercent = uiState.lowBatteryPercent,
                isTesting = uiState.isTesting,
                onNotificationFallbackChange = onNotificationFallbackChange,
                onLowBatteryChange = onLowBatteryChange,
                onLowBatteryPercentChange = onLowBatteryPercentChange,
                onLowBatteryPercentChangeFinished = onLowBatteryPercentChangeFinished,
                onSendLowBatteryTest = onSendLowBatteryTest,
            )

            Spacer(Modifier.height(16.dp))
            AppearanceCard(
                themeMode = uiState.themeMode,
                languageTag = uiState.languageTag,
                onThemeModeChange = onThemeModeChange,
                onLanguageChange = onLanguageChange,
            )
            Spacer(Modifier.height(16.dp))
        }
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
private fun SmtpSummaryCard(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    KuriCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Icon(
                    Icons.Filled.Email,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .padding(10.dp),
                )
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.config_title),
                    style = MaterialTheme.typography.titleMedium,
                )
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
                        color = AppTheme.colors.warning,
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = stringResource(R.string.config_edit),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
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
                            else R.drawable.ic_visibility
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
private fun SafeguardsCard(
    notificationFallback: Boolean,
    lowBatteryAlert: Boolean,
    lowBatteryPercent: Int,
    isTesting: Boolean,
    modifier: Modifier = Modifier,
    onNotificationFallbackChange: (Boolean) -> Unit,
    onLowBatteryChange: (Boolean) -> Unit,
    onLowBatteryPercentChange: (Int) -> Unit,
    onLowBatteryPercentChangeFinished: () -> Unit,
    onSendLowBatteryTest: () -> Unit,
) {
    KuriCard(modifier = modifier) {
        ToggleRow(
            title = stringResource(R.string.fallback_switch),
            subtitle = stringResource(R.string.fallback_subtitle),
            checked = notificationFallback,
            onCheckedChange = onNotificationFallbackChange,
        )
        HorizontalDivider(
            color = IceHairlineBorder,
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        ToggleRow(
            title = stringResource(R.string.battery_switch, lowBatteryPercent),
            subtitle = stringResource(R.string.battery_subtitle),
            checked = lowBatteryAlert,
            onCheckedChange = onLowBatteryChange,
        )
        AnimatedVisibility(
            visible = lowBatteryAlert,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                val sliderState = rememberSliderState(
                    value = lowBatteryPercent.toFloat(),
                    steps = SLIDER_STEP_COUNT,
                    trackRange = Settings.MIN_LOW_BATTERY_PERCENT.toFloat()..
                        Settings.MAX_LOW_BATTERY_PERCENT.toFloat(),
                )
                // The hoisted value stays authoritative; pushing it back every
                // recomposition mirrors what the deprecated value-based
                // overload did internally, so dragging still feels identical.
                sliderState.value = lowBatteryPercent.toFloat()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Slider(
                        state = sliderState,
                        onValueChange = { onLowBatteryPercentChange(percentageFromSlider(it)) },
                        onValueChangeFinished = onLowBatteryPercentChangeFinished,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.battery_percent_value, lowBatteryPercent),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onSendLowBatteryTest,
                    enabled = !isTesting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.battery_test_button))
                }
            }
        }
    }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceCard(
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
    val themeLabel = themeOptions.first { it.first == themeMode }.second
    val languageLabel = languageOptions.firstOrNull { it.first == languageTag }?.second
        ?: languageOptions.first().second

    KuriCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.appearance_general_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(16.dp))
        ValueSelectorRow(
            label = stringResource(R.string.theme_title),
            currentValue = themeLabel,
            options = themeOptions,
            onSelect = onThemeModeChange,
        )
        HorizontalDivider(
            color = IceHairlineBorder,
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        ValueSelectorRow(
            label = stringResource(R.string.language_title),
            currentValue = languageLabel,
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
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f),
        )
        Box {
            FilterChip(
                selected = true,
                onClick = { expanded = true },
                label = { Text(currentValue, maxLines = 1) },
                trailingIcon = {
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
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
private fun providerName(provider: MailProvider): String = stringResource(
    when (provider) {
        MailProvider.GMAIL -> R.string.provider_gmail
        MailProvider.QQ -> R.string.provider_qq
        MailProvider.NETEASE -> R.string.provider_163
    }
)

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    AppTheme {
        SettingsScreen(
            uiState = SettingsUiState(
                enabled = true,
                senderEmail = "sender@gmail.com",
                recipientsText = "me@example.com",
                keywords = Settings.DEFAULT_KEYWORDS,
                configComplete = true,
            ),
        )
    }
}

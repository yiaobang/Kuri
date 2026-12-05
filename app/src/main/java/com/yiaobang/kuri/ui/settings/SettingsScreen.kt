package com.yiaobang.kuri.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.data.Settings
import com.yiaobang.kuri.data.ThemeMode
import com.yiaobang.kuri.ui.components.KeywordSection
import com.yiaobang.kuri.ui.components.KuriCard
import com.yiaobang.kuri.ui.theme.KuriTheme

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

@Suppress("DEPRECATION") // PasswordVisualTransformation is required by the password-field spec.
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
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            SmtpCard(
                uiState = uiState,
                onProviderChange = onProviderChange,
                onSenderChange = onSenderChange,
                onPasswordChange = onPasswordChange,
                onRecipientsChange = onRecipientsChange,
                onPasswordVisibilityChange = onPasswordVisibilityChange,
                onUseSenderAsRecipient = onUseSenderAsRecipient,
                onSave = onSave,
                onSendTest = onSendTest,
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
            LanguageCard(languageTag = uiState.languageTag, onLanguageChange = onLanguageChange)

            Spacer(Modifier.height(16.dp))
            ThemeCard(themeMode = uiState.themeMode, onThemeModeChange = onThemeModeChange)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun SmtpCard(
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
    var expanded by remember { mutableStateOf(false) }
    val providers = MailProvider.entries.toList()
    val providerLabel = providerName(uiState.provider)

    KuriCard(modifier = modifier) {
        Text(stringResource(R.string.config_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = providerLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.config_provider_label)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                providers.forEach { provider ->
                    DropdownMenuItem(
                        text = { Text(providerName(provider)) },
                        onClick = {
                            onProviderChange(provider)
                            expanded = false
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = uiState.senderEmail,
            onValueChange = onSenderChange,
            label = { Text(stringResource(R.string.config_sender_label)) },
            placeholder = { Text(stringResource(R.string.config_sender_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.config_app_password_help),
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.appPassword,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.config_password_label)) },
            placeholder = { Text(stringResource(R.string.config_password_placeholder)) },
            singleLine = true,
            visualTransformation = if (uiState.passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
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
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.config_password_hint),
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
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
            Button(onClick = onSendTest, enabled = uiState.configComplete && !uiState.isTesting) {
                Text(
                    if (uiState.isTesting) stringResource(R.string.config_testing)
                    else stringResource(R.string.config_test_mail)
                )
            }
            Spacer(Modifier.size(8.dp))
            TextButton(onClick = onSave) { Text(stringResource(R.string.config_save)) }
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
        Text(stringResource(R.string.fallback_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.fallback_switch), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.fallback_subtitle), style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = notificationFallback, onCheckedChange = onNotificationFallbackChange)
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.battery_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.battery_switch, lowBatteryPercent),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(stringResource(R.string.battery_subtitle), style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = lowBatteryAlert, onCheckedChange = onLowBatteryChange)
        }
        // Smoothly reveal the threshold slider only while the alert is enabled.
        AnimatedVisibility(
            visible = lowBatteryAlert,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Slider(
                        value = lowBatteryPercent.toFloat(),
                        onValueChange = { onLowBatteryPercentChange(percentageFromSlider(it)) },
                        onValueChangeFinished = onLowBatteryPercentChangeFinished,
                        valueRange = Settings.MIN_LOW_BATTERY_PERCENT.toFloat()..
                            Settings.MAX_LOW_BATTERY_PERCENT.toFloat(),
                        steps = SLIDER_STEP_COUNT,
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

/** 10..50 in 5% increments: 7 intermediate ticks between the two endpoints. */
private const val SLIDER_STEP_COUNT = 7

/** Snap the raw slider value to the nearest 5% tick inside the allowed range. */
private fun percentageFromSlider(value: Float): Int =
    ((Math.round(value / 5f) * 5))
        .coerceAtLeast(Settings.MIN_LOW_BATTERY_PERCENT)
        .coerceAtMost(Settings.MAX_LOW_BATTERY_PERCENT)

@Suppress("DEPRECATION")
@Composable
private fun ThemeCard(
    themeMode: ThemeMode,
    modifier: Modifier = Modifier,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        stringResource(R.string.theme_follow_system) to ThemeMode.SYSTEM,
        stringResource(R.string.theme_light) to ThemeMode.LIGHT,
        stringResource(R.string.theme_dark) to ThemeMode.DARK,
    )
    val selectedLabel = options.firstOrNull { it.second == themeMode }?.first
        ?: options.first().first

    KuriCard(modifier = modifier) {
        Text(stringResource(R.string.theme_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.theme_title)) },
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (label, mode) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onThemeModeChange(mode)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun LanguageCard(
    languageTag: String,
    modifier: Modifier = Modifier,
    onLanguageChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        stringResource(R.string.language_follow_system) to "",
        stringResource(R.string.language_zh) to "zh-CN",
        stringResource(R.string.language_ja) to "ja",
        stringResource(R.string.language_en) to "en",
    )
    val selectedLabel = options.firstOrNull { it.second == languageTag }?.first
        ?: options.first().first

    KuriCard(modifier = modifier) {
        Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.language_title)) },
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (label, tag) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onLanguageChange(tag)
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
    KuriTheme {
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

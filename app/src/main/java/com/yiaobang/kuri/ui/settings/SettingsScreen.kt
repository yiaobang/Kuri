package com.yiaobang.kuri.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.ui.components.KeywordSection
import com.yiaobang.kuri.ui.components.StatusCheckCard
import com.yiaobang.kuri.ui.components.StatusRow
import com.yiaobang.kuri.ui.theme.KuriTheme

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect -> snackbarHostState.showSnackbar(effect.text) }
    }

    SettingsScreen(
        uiState = uiState,
        modifier = modifier,
        onEnabledChange = viewModel::onEnabledChange,
        onSenderChange = viewModel::onSenderChange,
        onPasswordChange = viewModel::onPasswordChange,
        onRecipientsChange = viewModel::onRecipientsChange,
        onForwardAllChange = viewModel::onForwardAllChange,
        onToggleKeyword = viewModel::onToggleKeyword,
        onRemoveKeyword = viewModel::onRemoveKeyword,
        onAddKeyword = viewModel::onAddKeyword,
        onNotificationFallbackChange = viewModel::onNotificationFallbackChange,
        onLowBatteryChange = viewModel::onLowBatteryChange,
        onLanguageChange = viewModel::onLanguageChange,
        onPasswordVisibilityChange = viewModel::onPasswordVisibilityChange,
        onUseSenderAsRecipient = viewModel::onUseSenderAsRecipient,
        onSave = viewModel::save,
        onSendTest = viewModel::sendTest,
        onRequestSmsPermission = onRequestSmsPermission,
        onRequestPhonePermission = onRequestPhonePermission,
        onOpenBatterySettings = onOpenBatterySettings,
        onOpenNotificationSettings = onOpenNotificationSettings,
    )
}

@Suppress("DEPRECATION") // PasswordVisualTransformation is required by the password-field spec.
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    modifier: Modifier = Modifier,
    onEnabledChange: (Boolean) -> Unit = {},
    onSenderChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onRecipientsChange: (String) -> Unit = {},
    onForwardAllChange: (Boolean) -> Unit = {},
    onToggleKeyword: (String) -> Unit = {},
    onRemoveKeyword: (String) -> Unit = {},
    onAddKeyword: (String) -> Unit = {},
    onNotificationFallbackChange: (Boolean) -> Unit = {},
    onLowBatteryChange: (Boolean) -> Unit = {},
    onLanguageChange: (String) -> Unit = {},
    onPasswordVisibilityChange: () -> Unit = {},
    onUseSenderAsRecipient: () -> Unit = {},
    onSave: () -> Unit = {},
    onSendTest: () -> Unit = {},
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.master_switch), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.master_switch_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = uiState.enabled, onCheckedChange = onEnabledChange)
            }
        }

        Spacer(Modifier.height(12.dp))
        StatusCheckCard(
            title = stringResource(R.string.status_title),
            icon = {},
        ) {
            StatusRow(
                label = stringResource(R.string.status_sms_permission),
                ok = uiState.smsPermissionGranted,
                actionLabel = stringResource(R.string.status_grant),
                onAction = onRequestSmsPermission,
            )
            StatusRow(
                label = stringResource(R.string.status_phone_permission),
                ok = uiState.phonePermissionGranted,
                actionLabel = stringResource(R.string.status_grant),
                onAction = onRequestPhonePermission,
            )
            StatusRow(
                label = stringResource(R.string.status_battery),
                ok = uiState.batteryOptimizationIgnored,
                actionLabel = stringResource(R.string.status_open_settings),
                onAction = onOpenBatterySettings,
            )
            if (uiState.notificationFallback) {
                StatusRow(
                    label = stringResource(R.string.status_notification_access),
                    ok = uiState.notificationAccessGranted,
                    actionLabel = stringResource(R.string.status_open_settings),
                    onAction = onOpenNotificationSettings,
                )
            }
            StatusRow(
                label = stringResource(R.string.status_config),
                ok = uiState.configComplete,
            )
            Text(
                text = stringResource(R.string.status_battery_hint),
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.config_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.senderEmail,
                    onValueChange = onSenderChange,
                    label = { Text(stringResource(R.string.config_sender_label)) },
                    placeholder = { Text(stringResource(R.string.config_sender_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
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
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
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
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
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

        Spacer(Modifier.height(12.dp))
        KeywordSection(
            keywords = uiState.keywords,
            forwardAll = uiState.forwardAll,
            onToggleForwardAll = onForwardAllChange,
            onToggleKeyword = onToggleKeyword,
            onRemoveKeyword = onRemoveKeyword,
            onAddKeyword = onAddKeyword,
        )

        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.fallback_switch), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.fallback_subtitle), style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = uiState.notificationFallback,
                        onCheckedChange = onNotificationFallbackChange,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.battery_switch), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.battery_subtitle), style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = uiState.lowBatteryAlert, onCheckedChange = onLowBatteryChange)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                val languageOptions = listOf(
                    stringResource(R.string.language_follow_system) to "",
                    stringResource(R.string.language_zh) to "zh-CN",
                    stringResource(R.string.language_ja) to "ja",
                    stringResource(R.string.language_en) to "en",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    languageOptions.forEach { (label, tag) ->
                        FilterChip(
                            selected = uiState.languageTag == tag,
                            onClick = { onLanguageChange(tag) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    KuriTheme {
        SettingsScreen(
            uiState = SettingsUiState(
                enabled = true,
                senderEmail = "sender@gmail.com",
                recipientsText = "me@example.com",
                keywords = com.yiaobang.kuri.data.Settings.DEFAULT_KEYWORDS,
                configComplete = true,
                smsPermissionGranted = true,
            ),
        )
    }
}

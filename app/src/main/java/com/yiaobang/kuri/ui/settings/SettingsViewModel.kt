package com.yiaobang.kuri.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yiaobang.kuri.R
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.data.Keyword
import com.yiaobang.kuri.data.Settings
import com.yiaobang.kuri.data.SettingsStore
import com.yiaobang.kuri.mail.SmtpSender
import com.yiaobang.kuri.util.LocaleManager
import com.yiaobang.kuri.util.PermissionChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class SettingsViewModel(
    application: Application,
    private val settingsStore: SettingsStore,
    private val smtpSender: SmtpSender,
) : AndroidViewModel(application) {

    private val checker = PermissionChecker(application)
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        val saved = settingsStore.load()
        _uiState.value = SettingsUiState(
            enabled = saved.enabled,
            senderEmail = saved.senderEmail,
            appPassword = saved.appPassword,
            recipientsText = saved.recipients.joinToString(", "),
            keywords = saved.keywords,
            forwardAll = saved.forwardAll,
            notificationFallback = saved.notificationFallback,
            lowBatteryAlert = saved.lowBatteryAlert,
            languageTag = LocaleManager.currentTag(),
            configComplete = saved.isConfigComplete,
            smsPermissionGranted = checker.smsGranted(),
            phonePermissionGranted = checker.phoneGranted(),
            batteryOptimizationIgnored = checker.batteryOptimizationIgnored(),
            notificationAccessGranted = checker.notificationAccessGranted(),
        )
    }

    fun refreshPermissions() {
        _uiState.update { state ->
            state.copy(
                smsPermissionGranted = checker.smsGranted(),
                phonePermissionGranted = checker.phoneGranted(),
                batteryOptimizationIgnored = checker.batteryOptimizationIgnored(),
                notificationAccessGranted = checker.notificationAccessGranted(),
            )
        }
    }

    fun onEnabledChange(value: Boolean) = persist { copy(enabled = value) }

    fun onSenderChange(value: String) = persist { copy(senderEmail = value) }

    fun onPasswordChange(value: String) = persist { copy(appPassword = value) }

    fun onRecipientsChange(value: String) = persist { copy(recipientsText = value) }

    fun onForwardAllChange(value: Boolean) = persist { copy(forwardAll = value) }

    fun onNotificationFallbackChange(value: Boolean) = persist { copy(notificationFallback = value) }

    fun onLowBatteryChange(value: Boolean) = persist { copy(lowBatteryAlert = value) }

    fun onPasswordVisibilityChange() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onLanguageChange(tag: String) {
        LocaleManager.apply(tag)
        _uiState.update { it.copy(languageTag = tag) }
    }

    fun onUseSenderAsRecipient() {
        val sender = _uiState.value.senderEmail
        if (sender.isNotBlank()) onRecipientsChange(sender)
    }

    fun onAddKeyword(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        persist { copy(keywords = keywords + Keyword(UUID.randomUUID().toString(), clean, true)) }
    }

    fun onToggleKeyword(id: String) = persist {
        copy(keywords = keywords.map { if (it.id == id) it.copy(enabled = !it.enabled) else it })
    }

    fun onRemoveKeyword(id: String) = persist { copy(keywords = keywords.filterNot { it.id == id }) }

    fun save() {
        settingsStore.save(_uiState.value.toSettings())
        emitSnackbar(getApplication<Application>().getString(R.string.config_saved))
    }

    fun sendTest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isTesting = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching { smtpSender.sendTest(settingsStore.load()) }
            }
            _uiState.update { it.copy(isTesting = false) }
            val app = getApplication<Application>()
            val message = result.fold(
                onSuccess = { app.getString(R.string.config_test_success) },
                onFailure = { error ->
                    app.getString(R.string.config_test_failure, error.message?.take(200).orEmpty())
                },
            )
            emitSnackbar(message)
        }
    }

    fun resendPending() {
        AppContainer.workScheduler.reschedulePending()
    }

    private fun persist(transform: SettingsUiState.() -> SettingsUiState) {
        _uiState.update { state ->
            val next = state.transform()
            settingsStore.save(next.toSettings())
            next.copy(configComplete = next.toSettings().isConfigComplete)
        }
    }

    private fun emitSnackbar(text: String) {
        viewModelScope.launch { _effects.send(SettingsEffect(text)) }
    }

    private fun SettingsUiState.toSettings(): Settings = Settings(
        enabled = enabled,
        senderEmail = senderEmail.trim(),
        appPassword = appPassword,
        recipients = recipientsText.split(Regex("[,\\n;]"))
            .map { it.trim() }
            .filter { it.contains('@') }
            .distinct(),
        keywords = keywords,
        forwardAll = forwardAll,
        notificationFallback = notificationFallback,
        lowBatteryAlert = lowBatteryAlert,
    )

    companion object {
        fun factory(application: Application): androidx.lifecycle.ViewModelProvider.Factory =
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    AppContainer.init(application)
                    return SettingsViewModel(
                        application,
                        AppContainer.settingsStore,
                        AppContainer.smtpSender,
                    ) as T
                }
            }
    }
}

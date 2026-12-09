package com.yiaobang.kuri.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.Keyword
import com.yiaobang.kuri.data.MailProvider
import com.yiaobang.kuri.data.MailSubjectMode
import com.yiaobang.kuri.data.Settings
import com.yiaobang.kuri.data.SettingsStore
import com.yiaobang.kuri.data.ThemeMode
import com.yiaobang.kuri.mail.SmtpSender
import com.yiaobang.kuri.sms.SimSlotRepository
import com.yiaobang.kuri.sms.SlotFilter
import com.yiaobang.kuri.util.LocaleManager
import com.yiaobang.kuri.work.BatteryAlerts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

class SettingsViewModel(
    application: Application,
    private val settingsStore: SettingsStore,
    private val smtpSender: SmtpSender,
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val saveMutex = Mutex()
    private var debouncePersistJob: Job? = null

    init {
        // Loads EncryptedSharedPreferences off the main thread.
        viewModelScope.launch(Dispatchers.IO) {
            val saved = settingsStore.load()
            val slots = SimSlotRepository.activeSlots(getApplication())
            _uiState.value = SettingsUiState(
                enabled = saved.enabled,
                provider = saved.provider,
                senderEmail = saved.senderEmail,
                appPassword = saved.appPassword,
                recipientsText = saved.recipients.joinToString(", "),
                keywords = saved.keywords,
                forwardAll = saved.forwardAll,
                availableSlots = slots,
                selectedSubscriptionIds = SlotFilter.resolveSelection(
                    saved.selectedSubscriptionIds,
                    slots.map { it.subscriptionId }.toSet(),
                ),
                notificationFallback = saved.notificationFallback,
                lowBatteryAlert = saved.lowBatteryAlert,
                lowBatteryPercent = saved.lowBatteryPercent,
                mailSubjectMode = saved.mailSubjectMode,
                customMailSubject = saved.customMailSubject,
                themeMode = AppContainer.appearanceStore.current(),
                languageTag = LocaleManager.currentTag(),
                configComplete = saved.isConfigComplete,
            )
        }
    }

    /** Re-reads the live SIM / eSIM list; a removed card resets the selection. */
    fun refreshSlots() {
        viewModelScope.launch(Dispatchers.IO) {
            val slots = SimSlotRepository.activeSlots(getApplication())
            val available = slots.map { it.subscriptionId }.toSet()
            val stored = settingsStore.load().selectedSubscriptionIds
            _uiState.update {
                it.copy(
                    availableSlots = slots,
                    selectedSubscriptionIds = SlotFilter.resolveSelection(stored, available),
                )
            }
        }
    }

    /**
     * Toggles one monitored slot. Deselecting the last remaining card is
     * rejected with a lightweight hint instead of emptying the selection.
     */
    fun onToggleSlot(subscriptionId: Int) {
        val state = _uiState.value
        val available = state.availableSlots.map { it.subscriptionId }.toSet()
        val next = SlotFilter.toggle(state.selectedSubscriptionIds, available, subscriptionId)
        if (next == null) {
            emitSnackbar(getApplication<Application>().getString(R.string.slot_min_one_toast))
            return
        }
        persist { copy(selectedSubscriptionIds = next) }
    }

    fun onEnabledChange(value: Boolean) = persist { copy(enabled = value) }

    fun onProviderChange(value: MailProvider) = persist { copy(provider = value) }

    fun onSenderChange(value: String) = persist(debounceMs = TEXT_DEBOUNCE_MS) { copy(senderEmail = value) }

    fun onPasswordChange(value: String) = persist(debounceMs = TEXT_DEBOUNCE_MS) { copy(appPassword = value) }

    fun onRecipientsChange(value: String) = persist(debounceMs = TEXT_DEBOUNCE_MS) { copy(recipientsText = value) }

    fun onForwardAllChange(value: Boolean) = persist { copy(forwardAll = value) }

    fun onNotificationFallbackChange(value: Boolean) = persist { copy(notificationFallback = value) }

    fun onLowBatteryChange(value: Boolean) {
        persist { copy(lowBatteryAlert = value) }
        // Requirement: turning the alert on (or saving a new threshold) checks
        // the battery immediately, so a raise that already covers the current
        // level alerts right away instead of waiting for the next event.
        if (value) checkBatteryNow()
    }

    fun onLowBatteryPercentChange(value: Int) =
        _uiState.update { it.copy(lowBatteryPercent = value) }

    fun onLowBatteryPercentChangeFinished() {
        persist { copy(lowBatteryPercent = lowBatteryPercent) }
        checkBatteryNow()
    }

    fun onMailSubjectModeChange(mode: MailSubjectMode) = persist { copy(mailSubjectMode = mode) }

    fun onCustomMailSubjectChange(value: String) =
        persist(debounceMs = TEXT_DEBOUNCE_MS) { copy(customMailSubject = value) }

    fun onThemeModeChange(mode: ThemeMode) {
        AppContainer.appearanceStore.set(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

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
        debouncePersistJob?.cancel()
        val settings = _uiState.value.toSettings()
        viewModelScope.launch(Dispatchers.IO) {
            saveMutex.withLock { settingsStore.save(settings) }
        }
        emitSnackbar(getApplication<Application>().getString(R.string.config_saved))
    }

    fun sendTest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isTesting = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching { smtpSender.sendTest(settingsStore.load()) }
            }
            finishTest(result, R.string.config_test_success)
        }
    }

    /**
     * One-tap low-battery test: bypasses the threshold and the 12-hour
     * cooldown and sends a real email with test-specific wording, purely to
     * verify the delivery chain. The threshold shown is the saved one.
     */
    fun sendLowBatteryTest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isTesting = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val settings = settingsStore.load()
                    val level = BatteryAlerts.readState(getApplication()).level
                    smtpSender.sendLowBatteryTest(settings, level)
                }
            }
            finishTest(result, R.string.battery_test_success)
        }
    }

    private fun finishTest(result: Result<Unit>, successMessage: Int) {
        _uiState.update { it.copy(isTesting = false) }
        val app = getApplication<Application>()
        val message = result.fold(
            onSuccess = { app.getString(successMessage) },
            onFailure = { error ->
                app.getString(R.string.config_test_failure, error.message?.take(200).orEmpty())
            },
        )
        emitSnackbar(message)
    }

    /** Immediate threshold re-check on the persisted settings; same rules, IO thread. */
    private fun checkBatteryNow() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { BatteryAlerts.evaluateAndSubmit(getApplication()) }
        }
    }

    private fun persist(
        debounceMs: Long = 0L,
        transform: SettingsUiState.() -> SettingsUiState,
    ) {
        _uiState.update { state ->
            val next = state.transform()
            next.copy(configComplete = next.toSettings().isConfigComplete)
        }
        debouncePersistJob?.cancel()
        debouncePersistJob = viewModelScope.launch(Dispatchers.IO) {
            if (debounceMs > 0L) delay(debounceMs)
            saveMutex.withLock { settingsStore.save(_uiState.value.toSettings()) }
        }
    }

    private fun emitSnackbar(text: String) {
        viewModelScope.launch { _effects.send(SettingsEffect(text)) }
    }

    private fun SettingsUiState.toSettings(): Settings = Settings(
        enabled = enabled,
        provider = provider,
        senderEmail = senderEmail.trim(),
        appPassword = appPassword.replace(Regex("\\s+"), ""),
        recipients = recipientsText.split(Regex("[,\\n;]"))
            .map { it.trim() }
            .filter { it.contains('@') }
            .distinct(),
        keywords = keywords,
        forwardAll = forwardAll,
        // An empty effective selection can only happen when no slot is readable;
        // persisting null keeps "monitor every available slot" as the default.
        selectedSubscriptionIds = selectedSubscriptionIds.takeIf { it.isNotEmpty() },
        notificationFallback = notificationFallback,
        lowBatteryAlert = lowBatteryAlert,
        // CRITICAL: without this the slider value is never persisted (stuck
        // at the 15% default) — the root cause of missed alerts.
        lowBatteryPercent = lowBatteryPercent,
        mailSubjectMode = mailSubjectMode,
        customMailSubject = customMailSubject.trim(),
    )

    companion object {
        private const val TEXT_DEBOUNCE_MS = 300L

        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    // Init already runs asynchronously on Dispatchers.IO (see KuriApp).
                    return SettingsViewModel(
                        application,
                        AppContainer.settingsStore,
                        AppContainer.smtpSender,
                    ) as T
                }
            }
    }
}

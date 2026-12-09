package com.yiaobang.kuri.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import com.yiaobang.kuri.data.LogStore
import com.yiaobang.kuri.data.SettingsStore
import com.yiaobang.kuri.data.StatsStore
import com.yiaobang.kuri.service.ForwardingService
import com.yiaobang.kuri.sms.SimSlotRepository
import com.yiaobang.kuri.sms.SlotFilter
import com.yiaobang.kuri.util.PermissionChecker
import com.yiaobang.kuri.work.BatteryAlerts
import com.yiaobang.kuri.work.WorkScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    application: Application,
    private val settingsStore: SettingsStore,
    private val logStore: LogStore,
    private val statsStore: StatsStore,
    private val workScheduler: WorkScheduler,
    private val checker: PermissionChecker,
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun refresh() {
        // Settings load touches EncryptedSharedPreferences and logs/stats read files;
        // keep all of it off the main thread.
        viewModelScope.launch(Dispatchers.IO) { applySnapshot() }
    }

    private fun applySnapshot() {
        val settings = settingsStore.load()
        val stats = statsStore.snapshot()
        val application = getApplication<Application>()
        val slots = SimSlotRepository.activeSlots(application)
        val available = slots.map { it.subscriptionId }.toSet()
        _uiState.value = HomeUiState(
            enabled = settings.enabled,
            provider = settings.provider,
            totalSent = stats.total,
            todaySent = stats.today,
            batteryLevel = BatteryAlerts.readState(application).level,
            logs = logStore.list(),
            availableSlots = slots,
            selectedSubscriptionIds = SlotFilter.resolveSelection(
                settings.selectedSubscriptionIds,
                available,
            ),
            smsGranted = checker.smsGranted(),
            phoneGranted = checker.phoneGranted(),
            batteryExempt = checker.batteryOptimizationIgnored(),
            notificationFallback = settings.notificationFallback,
            notificationAccessGranted = checker.notificationAccessGranted(),
            configComplete = settings.isConfigComplete,
        )
    }

    fun onEnabledChange(enabled: Boolean) {
        // Optimistic update: the switch must never lag behind the tap, and the
        // snapshot below has to observe the value that was just written. Saving
        // and reloading therefore share one coroutine instead of racing.
        _uiState.update { it.copy(enabled = enabled) }
        viewModelScope.launch(Dispatchers.IO) {
            // EncryptedSharedPreferences must never be touched on the main thread.
            settingsStore.save(settingsStore.load().copy(enabled = enabled))
            // Foreground keep-alive follows the manual switch: user on → start,
            // user off → stop; never armed by boot or any other trigger.
            if (enabled) {
                ForwardingService.start(getApplication())
            } else {
                ForwardingService.stop(getApplication())
            }
            // The 45-min battery sweep is likewise owned by the master switch.
            workScheduler.updateBatteryMonitoring(enabled)
            if (!enabled) workScheduler.cancelLowBattery()
            applySnapshot()
        }
    }

    fun retry(log: ForwardLog) {
        viewModelScope.launch(Dispatchers.IO) {
            logStore.update(log.id, ForwardStatus.PENDING, null)
            workScheduler.enqueue(log.copy(status = ForwardStatus.PENDING, error = null), replace = true)
            applySnapshot()
        }
    }

    fun clearLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            logStore.clear()
            applySnapshot()
            _effects.send(HomeEffect(getApplication<Application>().getString(R.string.log_cleared)))
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    // Init already runs asynchronously on Dispatchers.IO (see KuriApp);
                    // stores are only touched after AppContainer.ready flips true.
                    return HomeViewModel(
                        application,
                        AppContainer.settingsStore,
                        AppContainer.logStore,
                        AppContainer.statsStore,
                        AppContainer.workScheduler,
                        PermissionChecker(application),
                    ) as T
                }
            }
    }
}

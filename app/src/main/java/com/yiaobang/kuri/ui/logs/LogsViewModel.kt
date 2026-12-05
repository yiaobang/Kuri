package com.yiaobang.kuri.ui.logs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yiaobang.kuri.AppContainer
import com.yiaobang.kuri.R
import com.yiaobang.kuri.data.ForwardLog
import com.yiaobang.kuri.data.ForwardStatus
import com.yiaobang.kuri.data.LogStore
import com.yiaobang.kuri.work.WorkScheduler
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LogsViewModel(
    application: Application,
    private val logStore: LogStore,
    private val scheduler: WorkScheduler,
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LogsUiState())
    val uiState: StateFlow<LogsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LogsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun refresh() {
        _uiState.update { it.copy(logs = logStore.list()) }
    }

    fun retry(log: ForwardLog) {
        logStore.update(log.id, ForwardStatus.PENDING, null)
        scheduler.enqueue(log.copy(status = ForwardStatus.PENDING, error = null), replace = true)
        refresh()
    }

    fun clear() {
        logStore.clear()
        refresh()
        viewModelScope.launch {
            _effects.send(LogsEffect(getApplication<Application>().getString(R.string.log_cleared)))
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    AppContainer.init(application)
                    return LogsViewModel(
                        application,
                        AppContainer.logStore,
                        AppContainer.workScheduler,
                    ) as T
                }
            }
    }
}

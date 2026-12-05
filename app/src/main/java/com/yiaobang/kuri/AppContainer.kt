package com.yiaobang.kuri

import android.content.Context
import com.yiaobang.kuri.data.AppearanceStore
import com.yiaobang.kuri.data.DedupStore
import com.yiaobang.kuri.data.LogStore
import com.yiaobang.kuri.data.SettingsStore
import com.yiaobang.kuri.data.StatsStore
import com.yiaobang.kuri.mail.SmtpSender
import com.yiaobang.kuri.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lightweight manual dependency container: no Hilt, no KSP, no generated code. */
object AppContainer {

    lateinit var settingsStore: SettingsStore
        private set

    /** Created eagerly in Application.onCreate; assignable there before first frame. */
    lateinit var appearanceStore: AppearanceStore
    lateinit var logStore: LogStore
        private set
    lateinit var dedupStore: DedupStore
        private set
    lateinit var smtpSender: SmtpSender
        private set
    lateinit var workScheduler: WorkScheduler
        private set
    lateinit var statsStore: StatsStore
        private set

    @Volatile
    private var initialized = false

    /** True as soon as every store is constructed (Keystore work done off the main thread). */
    @Volatile
    var isReady = false
        private set

    private val readyFlow = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = readyFlow.asStateFlow()

    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Blocking init. Only call from background threads (workers, receivers on goAsync)
     * or from [initAsync]; never from Application/Activity onCreate on the main thread,
     * because EncryptedSharedPreferences touches AndroidKeyStore synchronously.
     */
    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val app = context.applicationContext
            settingsStore = SettingsStore(app)
            logStore = LogStore(app)
            dedupStore = DedupStore(app)
            smtpSender = SmtpSender(app)
            workScheduler = WorkScheduler(app)
            statsStore = StatsStore(app)
            initialized = true
            isReady = true
            readyFlow.value = true
        }
    }

    /** Moves Keystore/EncryptedSharedPreferences construction onto Dispatchers.IO. */
    fun initAsync(context: Context) {
        if (initialized) return
        initScope.launch { init(context) }
    }
}

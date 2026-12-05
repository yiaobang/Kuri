package com.yiaobang.kuri

import android.content.Context
import com.yiaobang.kuri.data.DedupStore
import com.yiaobang.kuri.data.LogStore
import com.yiaobang.kuri.data.SettingsStore
import com.yiaobang.kuri.data.StatsStore
import com.yiaobang.kuri.mail.SmtpSender
import com.yiaobang.kuri.work.WorkScheduler

/** Lightweight manual dependency container: no Hilt, no KSP, no generated code. */
object AppContainer {

    lateinit var settingsStore: SettingsStore
        private set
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
        }
    }
}

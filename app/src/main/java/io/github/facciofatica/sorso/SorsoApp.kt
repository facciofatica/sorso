package io.github.facciofatica.sorso

import android.app.Application
import io.github.facciofatica.sorso.data.SettingsStore
import io.github.facciofatica.sorso.data.SorsoDatabase
import io.github.facciofatica.sorso.data.WaterRepository
import io.github.facciofatica.sorso.reminders.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SorsoApp : Application() {
    val repository: WaterRepository by lazy {
        WaterRepository(SorsoDatabase.open(this).dao())
    }
    val settings: SettingsStore by lazy { SettingsStore(this) }
    val supporter: io.github.facciofatica.sorso.supporter.Supporter by lazy {
        io.github.facciofatica.sorso.supporter.Supporter(this, settings)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        // Alarms do not survive a restart of the phone; opening the app plans the next reminder again.
        scope.launch { ReminderScheduler.reschedule(this@SorsoApp, settings.current()) }
    }
}

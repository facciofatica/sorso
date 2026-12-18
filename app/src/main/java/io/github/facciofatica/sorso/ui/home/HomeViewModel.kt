package io.github.facciofatica.sorso.ui.home

import android.app.Application
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.facciofatica.sorso.SorsoApp
import io.github.facciofatica.sorso.data.Backup
import io.github.facciofatica.sorso.data.DayClock
import io.github.facciofatica.sorso.data.Settings
import io.github.facciofatica.sorso.data.SettingsStore
import io.github.facciofatica.sorso.data.Sip
import io.github.facciofatica.sorso.data.StreakStats
import io.github.facciofatica.sorso.data.WaterRepository
import io.github.facciofatica.sorso.data.computeStreak
import io.github.facciofatica.sorso.reminders.ReminderScheduler
import io.github.facciofatica.sorso.widget.SorsoWidgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class HomeState(
    val day: LocalDate,
    val totalMl: Int,
    val goalMl: Int,
    val loaded: Boolean,
) {
    val progress: Float get() = if (goalMl <= 0) 0f else totalMl.toFloat() / goalMl
    val percent: Int get() = Math.round(progress * 100)
}

/** Shared by every screen: today's water, the streak and the settings. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val app: Application,
    private val repository: WaterRepository,
    private val store: SettingsStore,
) : ViewModel() {

    /** Null until read from disk, so the first start screen does not flash. */
    val settings: StateFlow<Settings?> = store.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val clock: DayClock get() = DayClock(settings.value?.dayEndHour ?: DayClock.DEFAULT_DAY_END_HOUR)

    private val days: Flow<LocalDate> = settings.filterNotNull()
        .map { it.dayEndHour }
        .distinctUntilChanged()
        .flatMapLatest { DayClock(it).days() }

    val state: StateFlow<HomeState> = days
        .flatMapLatest { day ->
            combine(repository.totalFor(day.toEpochDay()), repository.goalFor(day.toEpochDay())) { total, goal ->
                HomeState(day, total, goal, loaded = true)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HomeState(clock.today(), 0, WaterRepository.DEFAULT_GOAL_ML, loaded = false),
        )

    val streak: StateFlow<StreakStats> = days
        .flatMapLatest { day ->
            combine(repository.dayTotals(), repository.goals()) { totals, goals ->
                computeStreak(totals, goals, day.toEpochDay())
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            computeStreak(emptyList(), emptyList(), clock.today().toEpochDay()),
        )

    val todaySips: StateFlow<List<Sip>> = days
        .flatMapLatest { repository.sipsFor(it.toEpochDay()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Two years of sips for the statistics page (hours, drinks, the time the goal is reached). */
    val statsSips: StateFlow<List<io.github.facciofatica.sorso.data.Sip>> = days
        .flatMapLatest { repository.sipsSince(it.toEpochDay() - 730) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Adds a drink and hands back its id, so the toast can undo exactly this one. */
    fun add(ml: Int, drink: io.github.facciofatica.sorso.data.Drink, onAdded: (Long) -> Unit) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            onAdded(repository.add(ml, now, clock.dayOf(now), drink, settings.value?.realHydration == true))
            SorsoWidgets.refresh(app)
        }
    }

    fun undo(id: Long) {
        viewModelScope.launch {
            repository.remove(id)
            SorsoWidgets.refresh(app)
        }
    }

    /** From today on; past days keep their goal, so the streak does not change behind your back. */
    fun setGoal(ml: Int) {
        viewModelScope.launch {
            repository.setGoal(ml, clock.today().toEpochDay())
            SorsoWidgets.refresh(app)
        }
    }

    fun finishOnboarding(goalMl: Int) {
        viewModelScope.launch {
            repository.setGoal(goalMl, clock.today().toEpochDay())
            store.update { it.copy(onboarded = true) }
        }
    }

    fun updateSettings(transform: (Settings) -> Settings) {
        viewModelScope.launch {
            store.update(transform)
            val now = store.current()
            ReminderScheduler.reschedule(app, now)
            SorsoWidgets.refresh(app)
            // The launcher icon changes when you leave the app (MainActivity.onStop): switching it while
            // the app is open makes Android close the app a few seconds later.
        }
    }

    fun export(uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val (sips, goals) = repository.exportAll()
                val text = Backup.encode(sips, goals)
                withContext(Dispatchers.IO) {
                    app.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
                }
            }.isSuccess
            onDone(ok)
        }
    }

    fun import(uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val text = withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
                }
                val (sips, goals) = Backup.decode(text)
                repository.replaceAll(sips, goals)
                SorsoWidgets.refresh(app)
            }.isSuccess
            onDone(ok)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SorsoApp
                HomeViewModel(app, app.repository, app.settings)
            }
        }
    }
}

package io.github.facciofatica.sorso.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.facciofatica.sorso.SorsoApp
import io.github.facciofatica.sorso.data.DayClock
import io.github.facciofatica.sorso.data.Sip
import io.github.facciofatica.sorso.data.StreakStats
import io.github.facciofatica.sorso.data.computeStreak
import io.github.facciofatica.sorso.data.WaterRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: WaterRepository,
    private val clock: DayClock = DayClock(),
) : ViewModel() {

    val state: StateFlow<HomeState> = clock.days()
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

    val streak: StateFlow<StreakStats> = clock.days()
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

    val todaySips: StateFlow<List<Sip>> = clock.days()
        .flatMapLatest { repository.sipsFor(it.toEpochDay()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Adds a drink and hands back its id, so the toast can undo exactly this one. */
    fun add(ml: Int, onAdded: (Long) -> Unit) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            onAdded(repository.add(ml, now, clock.dayOf(now)))
        }
    }

    fun undo(id: Long) {
        viewModelScope.launch { repository.remove(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SorsoApp
                HomeViewModel(app.repository)
            }
        }
    }
}

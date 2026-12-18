package io.github.facciofatica.sorso.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import io.github.facciofatica.sorso.SorsoApp
import io.github.facciofatica.sorso.data.DayClock
import io.github.facciofatica.sorso.data.computeStreak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest

/** What every widget shows; read once per update. */
data class WidgetData(
    val total: Int,
    val goal: Int,
    val streak: Int,
    /** Last seven days, oldest first: goal reached or not. */
    val week: List<Boolean>,
    val formats: List<Int>,
    val theme: io.github.facciofatica.sorso.data.ThemeMode = io.github.facciofatica.sorso.data.ThemeMode.Auto,
    val colors: io.github.facciofatica.sorso.data.ColorTheme = io.github.facciofatica.sorso.data.ColorTheme.Classic,
    val drinks: List<io.github.facciofatica.sorso.data.Drink> = List(3) { io.github.facciofatica.sorso.data.Drink.Water },
    /** Totals of the last seven days, oldest first (weekly widget). */
    val weekTotals: List<Int> = List(7) { 0 },
    /** Goals of the last seven days, oldest first. */
    val weekGoals: List<Int> = List(7) { 2000 },
    val supporter: Boolean = false,
    /** The logical day (it ends at the day-end hour): after midnight it is still yesterday. */
    val today: Long = java.time.LocalDate.now().toEpochDay(),
) {
    val fraction: Float get() = if (goal <= 0) 0f else (total.toFloat() / goal).coerceIn(0f, 1f)

    companion object {
        /**
         * Live data: the widgets collect this inside their content, so any change to the database
         * (from the app, the notification or another widget) redraws them. Loading once in
         * provideGlance would freeze them on the first value while the widget session is alive.
         */
        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        fun flow(context: Context): Flow<WidgetData> {
            val app = context.applicationContext as SorsoApp
            val repo = app.repository
            return app.settings.settings.flatMapLatest { settings ->
                DayClock(settings.dayEndHour).days().flatMapLatest { date ->
                    val today = date.toEpochDay()
                    combine(repo.dayTotals(), repo.goals()) { totals, goals ->
                        val stats = computeStreak(totals, goals, today)
                        WidgetData(
                            total = stats.todayTotal,
                            goal = stats.todayGoal,
                            streak = stats.current,
                            week = (today - 6..today).map { stats.result(it).achieved },
                            formats = settings.formats,
                            theme = settings.theme,
                            colors = settings.effectiveColors,
                            drinks = settings.drinks,
                            weekTotals = (today - 6..today).map { stats.result(it).total },
                            weekGoals = (today - 6..today).map { stats.result(it).goal },
                            supporter = settings.supporter,
                            today = today,
                        )
                    }
                }
            }
        }

        suspend fun load(context: Context): WidgetData = flow(context).first()
    }
}

object SorsoWidgets {
    suspend fun refresh(context: Context) {
        // A widget that fails to redraw must never break adding water.
        try {
            LevelWidget().updateAll(context)
            BarWidget().updateAll(context)
            StreakWidget().updateAll(context)
            WeekWidget().updateAll(context)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
        }
    }
}

class AddWaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val ml = parameters[ML] ?: return
        val drink = io.github.facciofatica.sorso.data.Drink.of(parameters[DRINK])
        val app = context.applicationContext as SorsoApp
        val settings = app.settings.current()
        val now = System.currentTimeMillis()
        app.repository.add(ml, now, DayClock(settings.dayEndHour).dayOf(now), drink, settings.realHydration)
        SorsoWidgets.refresh(context)
    }

    companion object {
        val ML = ActionParameters.Key<Int>("ml")
        val DRINK = ActionParameters.Key<String>("drink")
        fun params(ml: Int, drink: io.github.facciofatica.sorso.data.Drink) = actionParametersOf(ML to ml, DRINK to drink.key)
    }
}

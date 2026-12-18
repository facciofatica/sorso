package io.github.facciofatica.sorso.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import androidx.glance.color.ColorProvider
import io.github.facciofatica.sorso.SorsoApp
import io.github.facciofatica.sorso.data.DayClock
import io.github.facciofatica.sorso.data.computeStreak
import kotlinx.coroutines.flow.first

/** What every widget shows; read once per update. */
data class WidgetData(
    val total: Int,
    val goal: Int,
    val streak: Int,
    /** Last seven days, oldest first: goal reached or not. */
    val week: List<Boolean>,
    val formats: List<Int>,
) {
    val fraction: Float get() = if (goal <= 0) 0f else (total.toFloat() / goal).coerceIn(0f, 1f)

    companion object {
        suspend fun load(context: Context): WidgetData {
            val app = context.applicationContext as SorsoApp
            val settings = app.settings.current()
            val today = DayClock(settings.dayEndHour).today().toEpochDay()
            val repo = app.repository
            val stats = computeStreak(repo.dayTotals().first(), repo.goals().first(), today)
            return WidgetData(
                total = repo.totalFor(today).first(),
                goal = repo.goalFor(today).first(),
                streak = stats.current,
                week = (today - 6..today).map { stats.result(it).achieved },
                formats = settings.formats,
            )
        }
    }
}

object SorsoWidgets {
    suspend fun refresh(context: Context) {
        // A widget that fails to redraw must never break adding water.
        try {
            LevelWidget().updateAll(context)
            BarWidget().updateAll(context)
            StreakWidget().updateAll(context)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
        }
    }
}

/** Day/night pairs from the two themes. */
internal object WidgetColors {
    val paper = ColorProvider(day = Color(0xFFF1ECE2), night = Color(0xFF06141B))
    val water = ColorProvider(day = Color(0xFF2340E8), night = Color(0xFF0A857B))
    val ink = ColorProvider(day = Color(0xFF111111), night = Color.White)
    val onWater = ColorProvider(day = Color(0xFFF1ECE2), night = Color.White)
    val muted = ColorProvider(day = Color(0xFF4A4740), night = Color(0xB8FFFFFF))
    val accent = ColorProvider(day = Color(0xFF2340E8), night = Color(0xFFE4FF5C))
    val onAccent = ColorProvider(day = Color.White, night = Color(0xFF06141B))
    val line = ColorProvider(day = Color(0x24111111), night = Color(0x24FFFFFF))
    val dot = ColorProvider(day = Color(0xFF2340E8), night = Color(0xFFE4FF5C))
}

class AddWaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val ml = parameters[ML] ?: return
        val app = context.applicationContext as SorsoApp
        val settings = app.settings.current()
        val now = System.currentTimeMillis()
        app.repository.add(ml, now, DayClock(settings.dayEndHour).dayOf(now))
        SorsoWidgets.refresh(context)
    }

    companion object {
        val ML = ActionParameters.Key<Int>("ml")
        fun params(ml: Int) = actionParametersOf(ML to ml)
    }
}

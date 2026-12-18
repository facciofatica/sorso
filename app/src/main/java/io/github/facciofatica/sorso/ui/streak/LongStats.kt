package io.github.facciofatica.sorso.ui.streak

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.StreakStats
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.ui.settings.SupporterBadge
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle as DateStyle

/** One bar chart's data: a value per bar, the label under some bars, the goal line. */
private data class Chart(val values: List<Int>, val reached: List<Boolean>, val labels: List<String>, val goal: Int, val average: Int?)

/** Averages per day over the days since sorso was first used (earlier days are not zeros, they are unknown). */
private fun averageOver(stats: StreakStats, days: LongRange): Int? {
    val first = stats.firstDay ?: return null
    val counted = days.filter { it >= first }
    if (counted.isEmpty()) return null
    return counted.sumOf { stats.result(it).total } / counted.size
}

private fun charts(stats: StreakStats, locale: java.util.Locale): Triple<Chart, Chart, Chart> {
    val today = stats.today
    val goal = stats.todayGoal

    val month = (today - 29..today).map { stats.result(it) }
    val monthChart = Chart(
        values = month.map { it.total },
        reached = month.map { it.achieved },
        labels = month.mapIndexed { i, r -> if (i % 7 == 2 || i == month.lastIndex) LocalDate.ofEpochDay(r.day).dayOfMonth.toString() else "" },
        goal = goal,
        average = averageOver(stats, today - 29 until today),
    )

    val thisMonth = LocalDate.ofEpochDay(today).withDayOfMonth(1)
    val months = (11 downTo 0).map { thisMonth.minusMonths(it.toLong()) }
    val monthAverages = months.map { start ->
        val end = minOf(start.plusMonths(1).toEpochDay() - 1, today)
        averageOver(stats, start.toEpochDay()..end) ?: 0
    }
    val yearChart = Chart(
        values = monthAverages,
        reached = monthAverages.map { it >= goal },
        labels = months.map { it.month.getDisplayName(DateStyle.NARROW_STANDALONE, locale).uppercase(locale) },
        goal = goal,
        average = averageOver(stats, today - 364 until today),
    )

    // Last twelve full weeks, by weekday, Monday first.
    val range = (today - 84 until today).filter { stats.firstDay != null && it >= stats.firstDay }
    val byWeekday = DayOfWeek.entries.map { dow ->
        val days = range.filter { LocalDate.ofEpochDay(it).dayOfWeek == dow }
        if (days.isEmpty()) 0 else days.sumOf { stats.result(it).total } / days.size
    }
    val weekdayChart = Chart(
        values = byWeekday,
        reached = byWeekday.map { it >= goal },
        labels = DayOfWeek.entries.map { it.getDisplayName(DateStyle.SHORT_STANDALONE, locale).replaceFirstChar { c -> c.titlecase(locale) }.trimEnd('.') },
        goal = goal,
        average = null,
    )
    return Triple(monthChart, yearChart, weekdayChart)
}

/** Sostenitore: the month, the year and the week by weekday. Without it, a card that says what is inside. */
@Composable
fun LongStats(stats: StreakStats, supporter: Boolean, palette: SorsoPalette, onOpenSupporter: () -> Unit) {
    if (!supporter) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, palette.line, RoundedCornerShape(20.dp))
                .clickable(role = Role.Button, onClick = onOpenSupporter)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(stringResource(R.string.perk_stats_title), Modifier.weight(1f), style = heading(palette))
                SupporterBadge(palette)
            }
            Spacer(Modifier.height(6.dp))
            BasicText(stringResource(R.string.perk_stats_body), style = body(palette))
        }
        return
    }
    val locale = LocalConfiguration.current.locales[0]
    val (month, year, weekday) = remember(stats, locale) { charts(stats, locale) }
    Section(stringResource(R.string.stats_month), month, palette, locale)
    Spacer(Modifier.height(28.dp))
    Section(stringResource(R.string.stats_year), year, palette, locale)
    Spacer(Modifier.height(28.dp))
    Section(stringResource(R.string.stats_weekday), weekday, palette, locale)
}

private fun heading(palette: SorsoPalette) = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = palette.page)
private fun body(palette: SorsoPalette) = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, lineHeight = 1.4.em, color = palette.muted)

@Composable
private fun Section(title: String, chart: Chart, palette: SorsoPalette, locale: java.util.Locale) {
    Row(verticalAlignment = Alignment.Bottom) {
        BasicText(title, Modifier.weight(1f), style = heading(palette))
        chart.average?.let {
            BasicText(stringResource(R.string.stats_average, groupThousands(it, locale)), style = body(palette))
        }
    }
    Spacer(Modifier.height(12.dp))
    Bars(chart, palette)
}

@Composable
private fun Bars(chart: Chart, palette: SorsoPalette) {
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontFamily = Bricolage, fontSize = 11.sp, color = palette.muted)
    Canvas(Modifier.fillMaxWidth().height(140.dp)) {
        // Labels are drawn under their own bar, centred, so a narrow bar can carry a wider label.
        val labelH = 20.dp.toPx()
        val n = chart.values.size
        val slot = size.width / n
        chart.labels.forEachIndexed { i, label ->
            if (label.isEmpty()) return@forEachIndexed
            val layout = measurer.measure(label, labelStyle)
            val x = (i * slot + slot / 2 - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width)
            drawText(layout, topLeft = Offset(x, size.height - layout.size.height))
        }
        val chartH = size.height - labelH
        drawBars(chart, palette, n, slot, chartH)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBars(chart: Chart, palette: SorsoPalette, n: Int, slot: Float, chartH: Float) {
    run {
        val gap = if (n > 20) slot * 0.3f else slot * 0.22f
        val barW = slot - gap
        // A little headroom above the tallest bar or the goal line.
        val top = (maxOf(chart.values.maxOrNull() ?: 0, chart.goal) * 1.1f).toInt().coerceAtLeast(1)
        val radius = CornerRadius(minOf(barW / 2, 6.dp.toPx()))
        chart.values.forEachIndexed { i, v ->
            val x = i * slot + gap / 2
            drawRoundRect(palette.line, Offset(x, 0f), Size(barW, chartH), radius)
            if (v > 0) {
                val h = (chartH * v / top).coerceAtLeast(barW.coerceAtMost(chartH))
                drawRoundRect(if (chart.reached[i]) palette.streak else palette.reachedDay, Offset(x, chartH - h), Size(barW, h), radius)
            }
        }
        val gy = chartH - chartH * chart.goal / top
        drawRect(palette.page, Offset(0f, gy - 0.75.dp.toPx()), Size(size.width, 1.5.dp.toPx()))
    }
}

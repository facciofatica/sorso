package io.github.facciofatica.sorso.ui.streak

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.StreakStats
import io.github.facciofatica.sorso.ui.common.BackHeader
import io.github.facciofatica.sorso.ui.common.HomeSide
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.BricolageDisplay
import io.github.facciofatica.sorso.ui.theme.LocalPalette
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.WeekFields

private val TankHeight = 400.dp

@Composable
fun StreakScreen(
    stats: StreakStats,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    supporter: Boolean = false,
    onOpenSupporter: () -> Unit = {},
    onOpenStats: () -> Unit = {},
) {
    val palette = LocalPalette.current
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.background)
            // The status bar stays clear: the page scrolls below it, not under the clock.
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
            .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 32.dp),
    ) {
        BackHeader(palette, HomeSide.Left, onBack)
        Spacer(Modifier.height(24.dp))
        if (stats.hasHistory) {
            Heading(stats, palette)
            Spacer(Modifier.height(40.dp))
            Reservoir(stats, palette, reduceMotion)
            Spacer(Modifier.height(24.dp))
            Body(stringResource(R.string.streak_explain), palette)
        } else {
            FirstDay(stats, palette)
        }
        Spacer(Modifier.height(32.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        Spacer(Modifier.height(32.dp))
        MonthCalendar(stats, palette)
        Spacer(Modifier.height(24.dp))
        Stats(stats, palette)
        Spacer(Modifier.height(32.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        Spacer(Modifier.height(32.dp))
        LongStats(supporter, palette, onOpenSupporter, onOpenStats)
    }
}

@Composable
private fun Heading(stats: StreakStats, palette: SorsoPalette) {
    Row(verticalAlignment = Alignment.Bottom) {
        BasicText(
            stats.current.toString(),
            style = TextStyle(
                fontFamily = BricolageDisplay,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 96.sp,
                letterSpacing = (-0.04).em,
                lineHeight = 0.9.em,
                color = palette.streak,
            ),
        )
        Spacer(Modifier.width(10.dp))
        BasicText(
            pluralStringResource(R.plurals.days_in_a_row, stats.current),
            Modifier.padding(bottom = 10.dp),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = palette.page),
        )
    }
    Spacer(Modifier.height(4.dp))
    val line = when {
        stats.current == 0 -> stringResource(R.string.record_zero, stats.record)
        stats.current >= stats.record -> stringResource(R.string.record_now)
        else -> stringResource(R.string.record_missing, stats.record, stats.record - stats.current)
    }
    Body(line, palette, size = 15)
}

private data class Mark(val days: Int, val label: Int, val isRecord: Boolean = false)

/** The tank is scaled to the next round milestone above the current run and the record. */
private fun scaleFor(stats: StreakStats): Int {
    val top = maxOf(stats.current, stats.record)
    return listOf(30, 60, 90, 180, 365).firstOrNull { it >= top + 3 } ?: (((top / 365) + 1) * 365)
}

private fun marksFor(stats: StreakStats, scale: Int): List<Mark> {
    val milestones = listOf(
        Mark(7, R.string.milestone_week),
        Mark(14, R.string.milestone_two_weeks),
        Mark(30, R.string.milestone_month),
        Mark(60, R.string.milestone_two_months),
        Mark(90, R.string.milestone_three_months),
        Mark(180, R.string.milestone_half_year),
        Mark(365, R.string.milestone_year),
    ).filter { it.days <= scale }
    val showRecord = stats.record > stats.current
    if (!showRecord) return milestones
    val gap = scale * 0.1f
    return (milestones.filter { kotlin.math.abs(it.days - stats.record) >= gap } +
        Mark(stats.record, R.string.milestone_record, isRecord = true)).sortedBy { it.days }
}

@Composable
private fun Reservoir(stats: StreakStats, palette: SorsoPalette, reduceMotion: Boolean) {
    val scale = scaleFor(stats)
    val marks = marksFor(stats, scale)
    val shown = remember { Animatable(if (reduceMotion) stats.current.toFloat() else 0f) }
    LaunchedEffect(stats.current) {
        if (reduceMotion) shown.snapTo(stats.current.toFloat())
        else shown.animateTo(stats.current.toFloat(), tween(40 * stats.current.coerceAtMost(60), easing = LinearEasing))
    }
    Row(Modifier.fillMaxWidth().height(TankHeight)) {
        Canvas(
            Modifier
                .width(148.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(36.dp))
                .border(2.dp, palette.tankBorder, RoundedCornerShape(36.dp)),
        ) {
            val layer = size.height / scale
            val visible = shown.value.toInt()
            for (i in 0 until visible) {
                val top = size.height - (i + 1) * layer
                val color = when {
                    i == stats.current - 1 -> palette.streak
                    i % 2 == 1 -> palette.strataB
                    else -> palette.strataA
                }
                drawRect(color, Offset(0f, top), Size(size.width, layer))
                drawRect(palette.background.copy(alpha = 0.6f), Offset(0f, top), Size(size.width, 1.dp.toPx()))
            }
        }
        Spacer(Modifier.width(20.dp))
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
            marks.forEach { mark ->
                val reached = mark.days <= stats.current
                val y = maxHeight * (1f - mark.days.toFloat() / scale)
                Row(
                    Modifier.offset(y = y - 20.dp).height(40.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(14.dp, 2.dp).background(if (reached) palette.streak else palette.line))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        BasicText(
                            pluralStringResource(R.plurals.n_days, mark.days, mark.days),
                            style = TextStyle(
                                fontFamily = Bricolage,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = if (reached) palette.streak else palette.page,
                            ),
                        )
                        val label = stringResource(mark.label)
                        BasicText(
                            if (reached && !mark.isRecord) stringResource(R.string.milestone_done, label) else label,
                            style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, color = palette.muted),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstDay(stats: StreakStats, palette: SorsoPalette) {
    val locale = LocalConfiguration.current.locales[0]
    BasicText(
        stringResource(R.string.first_layer_title),
        style = TextStyle(
            fontFamily = Bricolage,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 40.sp,
            letterSpacing = (-0.03).em,
            lineHeight = 1.05.em,
            color = palette.page,
        ),
    )
    Spacer(Modifier.height(12.dp))
    Body(stringResource(R.string.first_layer_body), palette, size = 15)
    Spacer(Modifier.height(32.dp))
    Row(Modifier.fillMaxWidth().height(260.dp)) {
        Canvas(Modifier.width(148.dp).fillMaxHeight()) {
            val stroke = 2.dp.toPx()
            drawRoundRect(
                color = palette.tankBorder,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = CornerRadius(36.dp.toPx()),
                style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
            )
        }
    }
    Spacer(Modifier.height(24.dp))
    val text = if (stats.todayTotal >= stats.todayGoal) {
        stringResource(R.string.first_layer_done)
    } else {
        stringResource(
            R.string.first_layer_today,
            groupThousands(stats.todayTotal, locale),
            groupThousands(stats.todayGoal - stats.todayTotal, locale),
        )
    }
    BasicText(
        text,
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(palette.card).padding(horizontal = 16.dp, vertical = 14.dp),
        style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, lineHeight = 1.45.em, color = palette.muted),
    )
}

@Composable
private fun MonthCalendar(stats: StreakStats, palette: SorsoPalette) {
    val locale = LocalConfiguration.current.locales[0]
    val today = LocalDate.ofEpochDay(stats.today)
    val first = today.withDayOfMonth(1)
    // A language without a region (e.g. "it") would fall back to Sunday; Monday fits most of Europe.
    val firstDow = if (locale.country.isEmpty()) java.time.DayOfWeek.MONDAY else WeekFields.of(locale).firstDayOfWeek
    val leading = (first.dayOfWeek.value - firstDow.value + 7) % 7
    val daysInMonth = today.lengthOfMonth()
    val counted = (1..today.dayOfMonth).map { first.plusDays(it - 1L).toEpochDay() }
        .filter { stats.firstDay != null && it >= stats.firstDay }
    val reached = counted.count { stats.result(it).achieved }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        BasicText(
            today.month.getDisplayName(DateTextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.titlecase(locale) },
            Modifier.weight(1f),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = palette.page),
        )
        BasicText(
            pluralStringResource(R.plurals.month_goals, reached, reached, counted.size),
            style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, color = palette.muted),
        )
    }
    Spacer(Modifier.height(14.dp))
    val cells: List<Int?> = List(leading) { null } + (1..daysInMonth).toList()
    val weekdays = (0..6).map { firstDow.plus(it.toLong()).getDisplayName(DateTextStyle.NARROW_STANDALONE, locale) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth()) {
            weekdays.forEach {
                BasicText(
                    it,
                    Modifier.weight(1f),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = palette.muted, textAlign = TextAlign.Center),
                )
            }
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                (0 until 7).forEach { i ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val dayOfMonth = week.getOrNull(i)
                        if (dayOfMonth != null) DayCell(first.plusDays(dayOfMonth - 1L), stats, palette)
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Legend(palette.streak, stringResource(R.string.legend_streak), palette)
        Legend(palette.reachedDay, stringResource(R.string.legend_reached), palette)
    }
}

@Composable
private fun DayCell(date: LocalDate, stats: StreakStats, palette: SorsoPalette) {
    val day = date.toEpochDay()
    val result = stats.result(day)
    val inRun = day in stats.currentDays
    val future = day > stats.today
    val fill = if (future) 0f else result.fraction
    val fillColor = if (inRun) palette.streak else palette.reachedDay
    val labelColor = when {
        inRun -> palette.streakContent
        fill >= 0.6f -> palette.reachedDayContent
        else -> palette.page
    }
    Box(
        Modifier
            .size(40.dp)
            .alpha(if (future) 0.5f else 1f)
            .clip(CircleShape)
            .border(
                if (day == stats.today) 2.dp else 1.dp,
                if (day == stats.today) palette.page else palette.line,
                CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (fill > 0f) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(fill)
                    .background(fillColor),
            )
        }
        BasicText(
            date.dayOfMonth.toString(),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = labelColor),
        )
    }
}

@Composable
private fun Legend(color: Color, label: String, palette: SorsoPalette) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        BasicText(label, style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, color = palette.muted))
    }
}

@Composable
private fun Stats(stats: StreakStats, palette: SorsoPalette) {
    val locale = LocalConfiguration.current.locales[0]
    val liters = remember(stats.averageMl, locale) {
        stats.averageMl?.let {
            NumberFormat.getNumberInstance(locale).apply {
                minimumFractionDigits = 1
                maximumFractionDigits = 1
            }.format(it / 1000.0) + " L"
        } ?: "–"
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard(stats.record.toString(), stringResource(R.string.stat_record), palette, Modifier.weight(1f))
        StatCard(liters, stringResource(R.string.stat_average), palette, Modifier.weight(1f))
        StatCard(stats.successPercent?.let { "$it%" } ?: "–", stringResource(R.string.stat_success), palette, Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(value: String, label: String, palette: SorsoPalette, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(palette.card).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        BasicText(value, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = palette.page))
        BasicText(label, style = TextStyle(fontFamily = Bricolage, fontSize = 12.sp, color = palette.muted))
    }
}

@Composable
private fun Body(text: String, palette: SorsoPalette, size: Int = 14) {
    BasicText(
        text,
        style = TextStyle(fontFamily = Bricolage, fontSize = size.sp, lineHeight = 1.45.em, color = palette.muted),
    )
}

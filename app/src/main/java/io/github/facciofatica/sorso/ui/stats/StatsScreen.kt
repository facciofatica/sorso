package io.github.facciofatica.sorso.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.Drink
import io.github.facciofatica.sorso.data.HeatDay
import io.github.facciofatica.sorso.data.Insights
import io.github.facciofatica.sorso.data.PeriodStats
import io.github.facciofatica.sorso.data.Sip
import io.github.facciofatica.sorso.data.StatsPeriod
import io.github.facciofatica.sorso.data.StreakStats
import io.github.facciofatica.sorso.ui.common.BackHeader
import io.github.facciofatica.sorso.ui.common.HomeSide
import io.github.facciofatica.sorso.ui.home.drinkColor
import io.github.facciofatica.sorso.ui.home.drinkName
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.BricolageDisplay
import io.github.facciofatica.sorso.ui.theme.LocalPalette
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateStyle
import java.util.Locale

/**
 * Sostenitore statistics, a page of their own to the right of the streak. Each section says something
 * in words as well as in bars; with too little data it says what is missing instead of drawing zeros.
 */
@Composable
fun StatsScreen(
    stats: StreakStats,
    sips: List<Sip>,
    dayEndHour: Int,
    onBack: () -> Unit,
    initialPeriod: StatsPeriod = StatsPeriod.Month,
) {
    val palette = LocalPalette.current
    val locale = LocalConfiguration.current.locales[0]
    var period by rememberSaveable { mutableStateOf(initialPeriod) }
    val data = remember(stats, sips, period, dayEndHour) { Insights.period(period, stats, sips, dayEndHour) }
    val year = remember(stats) { Insights.year(stats) }
    Column(
        Modifier
            .fillMaxSize()
            .background(palette.background)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
            .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 32.dp),
    ) {
        BackHeader(palette, HomeSide.Left, onBack, label = stringResource(R.string.back_streak))
        Spacer(Modifier.height(24.dp))
        BasicText(
            stringResource(R.string.stats_title),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, letterSpacing = (-0.02).em, color = palette.page),
        )
        Spacer(Modifier.height(18.dp))
        PeriodSwitch(period, palette) { period = it }
        Spacer(Modifier.height(22.dp))
        Overview(data, palette, locale)
        Spacer(Modifier.height(36.dp))
        Hours(data, palette)
        Spacer(Modifier.height(36.dp))
        Year(year, palette, locale)
        Spacer(Modifier.height(36.dp))
        Drinks(data, palette, locale)
    }
}

@Composable
private fun PeriodSwitch(selected: StatsPeriod, palette: SorsoPalette, onSelect: (StatsPeriod) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.card)
            .border(1.dp, palette.line, RoundedCornerShape(24.dp))
            .padding(4.dp),
    ) {
        StatsPeriod.entries.forEach { p ->
            val on = p == selected
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (on) palette.accent else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(p) },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    stringResource(
                        when (p) {
                            StatsPeriod.Week -> R.string.period_week
                            StatsPeriod.Month -> R.string.period_month
                            StatsPeriod.Year -> R.string.period_year
                        },
                    ),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (on) palette.accentContent else palette.page),
                )
            }
        }
    }
}

private fun liters(ml: Int, locale: Locale, decimals: Int = 2) = String.format(locale, "%.${decimals}f", ml / 1000f)

private fun monthName(day: Long, locale: Locale) =
    LocalDate.ofEpochDay(day).month.getDisplayName(DateStyle.FULL_STANDALONE, locale).lowercase(locale)

private fun caps(palette: SorsoPalette) =
    TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.08.em, color = palette.muted)

private fun heading(palette: SorsoPalette) =
    TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = palette.page)

private fun body(color: Color) = TextStyle(fontFamily = Bricolage, fontSize = 15.sp, lineHeight = 1.4.em, color = color)

@Composable
private fun Overview(data: PeriodStats, palette: SorsoPalette, locale: Locale) {
    val label = when (data.period) {
        StatsPeriod.Week -> stringResource(R.string.stats_label_week)
        StatsPeriod.Month -> stringResource(R.string.stats_label_month, monthName(data.to, locale))
        StatsPeriod.Year -> stringResource(R.string.stats_label_year)
    }
    BasicText(label.uppercase(locale), style = caps(palette))
    Spacer(Modifier.height(6.dp))
    if (data.averageMl == null) {
        Spacer(Modifier.height(8.dp))
        BasicText(stringResource(R.string.stats_nothing), style = body(palette.muted))
        return
    }
    Row(verticalAlignment = Alignment.Bottom) {
        BasicText(
            liters(data.averageMl, locale),
            style = TextStyle(fontFamily = BricolageDisplay, fontWeight = FontWeight.ExtraBold, fontSize = 64.sp, letterSpacing = (-0.04).em, lineHeight = 1.em, color = palette.page),
        )
        Spacer(Modifier.width(6.dp))
        BasicText("L", Modifier.padding(bottom = 8.dp), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = palette.page))
        Spacer(Modifier.weight(1f))
        data.deltaPercent?.takeIf { it != 0 }?.let { d ->
            val signed = (if (d > 0) "+" else if (d < 0) "−" else "") + "${kotlin.math.abs(d)}%"
            val prevMonth = LocalDate.ofEpochDay(data.from).minusMonths(1).month.getDisplayName(DateStyle.SHORT_STANDALONE, locale).lowercase(locale).trimEnd('.')
            val text = when (data.period) {
                StatsPeriod.Week -> stringResource(R.string.delta_week, signed)
                StatsPeriod.Month -> stringResource(R.string.delta_month, signed, prevMonth)
                StatsPeriod.Year -> stringResource(R.string.delta_year, signed)
            }
            Box(
                Modifier
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (d >= 0) palette.accent else palette.card)
                    .border(1.dp, if (d >= 0) Color.Transparent else palette.line, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                BasicText(text, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (d >= 0) palette.accentContent else palette.page))
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    PeriodChart(data, palette, locale)
    Spacer(Modifier.height(18.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumberCard("${data.reachedDays}/${data.knownDays}", stringResource(R.string.stats_goals_label), palette, Modifier.weight(1f))
        NumberCard(
            data.bestDayMl?.let { stringResource(R.string.liters, liters(it, locale, 1)) } ?: "–",
            stringResource(R.string.stats_record_label),
            palette,
            Modifier.weight(1f),
        )
    }
    Spacer(Modifier.height(10.dp))
    WeekdayInsight(data, palette, locale)
    data.reachMinute?.let { m ->
        Spacer(Modifier.height(10.dp))
        InsightCard(
            palette,
            filled = false,
            title = stringResource(R.string.reach_usual, clock(m)),
            body = data.reachMinuteBefore?.takeIf { kotlin.math.abs(it - m) >= 15 }?.let { stringResource(R.string.reach_before, clock(it)) },
        )
    }
}

private fun clock(minutes: Int): String {
    val m = minutes % (24 * 60)
    return "%d:%02d".format(m / 60, m % 60)
}

@Composable
private fun NumberCard(value: String, label: String, palette: SorsoPalette, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.card)
            .border(1.dp, palette.line, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        BasicText(value, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = palette.page))
        BasicText(label, style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, color = palette.muted))
    }
}

/** A sentence about the data: bold first sentence, plain second one. */
@Composable
private fun InsightCard(palette: SorsoPalette, filled: Boolean, title: String, body: String?, extra: @Composable () -> Unit = {}) {
    val fg = if (filled) palette.accentContent else palette.page
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (filled) palette.accent else palette.card)
            .border(1.dp, if (filled) Color.Transparent else palette.line, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        BasicText(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(title) }
                if (body != null) append(" $body")
            },
            style = body(fg),
        )
        extra()
    }
}

@Composable
private fun WeekdayInsight(data: PeriodStats, palette: SorsoPalette, locale: Locale) {
    val missing = Insights.WEEKDAY_DAYS_NEEDED - data.weekdayDays
    when {
        missing > 0 -> InsightCard(
            palette,
            filled = false,
            title = stringResource(R.string.weekday_wait_title),
            body = pluralStringResource(R.plurals.weekday_wait_body, missing, missing),
        ) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(Insights.WEEKDAY_DAYS_NEEDED) { i ->
                    Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (i < data.weekdayDays) palette.streak else palette.line))
                }
            }
        }
        data.bestWeekday != null -> InsightCard(
            palette,
            filled = true,
            title = stringResource(
                listOf(
                    R.string.weekday_is_yours_1, R.string.weekday_is_yours_2, R.string.weekday_is_yours_3, R.string.weekday_is_yours_4,
                    R.string.weekday_is_yours_5, R.string.weekday_is_yours_6, R.string.weekday_is_yours_7,
                )[data.bestWeekday.value - 1],
            ),
            body = stringResource(R.string.weekday_extra, data.bestWeekdayExtraMl),
        )
        else -> InsightCard(palette, filled = false, title = stringResource(R.string.weekday_even), body = null)
    }
}

/** Bars of the period with the goal line; tap a bar to read it. The best one starts selected. */
@Composable
private fun PeriodChart(data: PeriodStats, palette: SorsoPalette, locale: Locale) {
    val measurer = rememberTextMeasurer()
    val bars = data.bars
    val best = bars.indices.maxByOrNull { bars[it].value }?.takeIf { bars[it].value > 0 }
    var selected by remember(data.period, data.to) { mutableStateOf(best) }
    val labelStyle = TextStyle(fontFamily = Bricolage, fontSize = 11.sp, color = palette.muted)
    val goalStyle = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = palette.page)
    val tipStyle = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = palette.background)
    val dayFormat = remember(locale) { DateTimeFormatter.ofPattern("EEE d", locale) }
    val monthFormat = remember(locale) { DateTimeFormatter.ofPattern("MMMM", locale) }
    val labels = bars.mapIndexed { i, b ->
        val date = LocalDate.ofEpochDay(b.start)
        when (data.period) {
            StatsPeriod.Week -> date.dayOfWeek.getDisplayName(DateStyle.NARROW_STANDALONE, locale)
            StatsPeriod.Month -> if (date.dayOfMonth == 1 || date.dayOfMonth % 7 == 1 || i == bars.lastIndex) date.dayOfMonth.toString() else ""
            StatsPeriod.Year -> date.month.getDisplayName(DateStyle.NARROW_STANDALONE, locale)
        }
    }
    val tip = selected?.let { i ->
        val b = bars[i]
        val date = LocalDate.ofEpochDay(b.start)
        if (data.period == StatsPeriod.Year) {
            stringResource(R.string.bar_tip_average, monthFormat.format(date), groupThousands(b.value, locale))
        } else {
            stringResource(R.string.bar_tip, dayFormat.format(date).trimEnd('.'), groupThousands(b.value, locale))
        }
    }
    val goalLabel = stringResource(R.string.goal_line, liters(data.goal, locale, 1).trimEnd('0').trimEnd(',', '.'))
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .semantics { contentDescription = tip ?: "" }
            .pointerInput(bars) {
                detectTapGestures { p ->
                    val i = (p.x / (size.width / bars.size)).toInt().coerceIn(0, bars.lastIndex)
                    selected = if (selected == i) null else i
                }
            },
    ) {
        val n = bars.size
        val slot = size.width / n
        val labelH = 20.dp.toPx()
        val tipH = 30.dp.toPx()
        val chartTop = tipH
        val chartH = size.height - labelH - chartTop
        val gap = if (n > 20) slot * 0.28f else slot * 0.22f
        val barW = slot - gap
        val top = (maxOf(bars.maxOfOrNull { it.value } ?: 0, data.goal) * 1.08f).coerceAtLeast(1f)
        val radius = CornerRadius(minOf(barW / 2, 6.dp.toPx()))
        bars.forEachIndexed { i, b ->
            val x = i * slot + gap / 2
            if (b.value > 0) {
                val h = (chartH * b.value / top).coerceAtLeast(barW.coerceAtMost(chartH))
                val color = when {
                    i == selected -> palette.page
                    b.reached -> palette.streak
                    else -> palette.reachedDay
                }
                drawRoundRect(color, Offset(x, chartTop + chartH - h), Size(barW, h), radius)
            } else {
                drawRoundRect(palette.line, Offset(x, chartTop + chartH - 3.dp.toPx()), Size(barW, 3.dp.toPx()), CornerRadius(1.5.dp.toPx()))
            }
            val label = labels[i]
            if (label.isNotEmpty()) {
                val layout = measurer.measure(label, labelStyle)
                val lx = (i * slot + slot / 2 - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width)
                drawText(layout, topLeft = Offset(lx, size.height - layout.size.height))
            }
        }
        // Goal: a dashed line with its value at the right end, above the line.
        val gy = chartTop + chartH - chartH * data.goal / top
        drawLine(
            palette.page.copy(alpha = 0.7f), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
        )
        val g = measurer.measure(goalLabel, goalStyle)
        drawRect(palette.background, Offset(size.width - g.size.width - 8.dp.toPx(), gy - g.size.height - 4.dp.toPx()), Size(g.size.width + 8.dp.toPx(), g.size.height + 2.dp.toPx()))
        drawText(g, topLeft = Offset(size.width - g.size.width, gy - g.size.height - 3.dp.toPx()))
        // Tooltip over the selected bar.
        if (selected != null && tip != null) {
            val i = selected!!
            val t = measurer.measure(tip, tipStyle)
            val padX = 8.dp.toPx()
            val w = t.size.width + padX * 2
            val h = t.size.height + 8.dp.toPx()
            val cx = i * slot + slot / 2
            val left = (cx - w / 2).coerceIn(0f, size.width - w)
            drawRoundRect(palette.page, Offset(left, 0f), Size(w, h), CornerRadius(8.dp.toPx()))
            drawText(t, topLeft = Offset(left + padX, 4.dp.toPx()))
        }
    }
}

/** The four moments of the day; evening runs past midnight until the day closes. */
private val Moments = listOf(
    Triple(R.string.moment_morning, 5, 12),
    Triple(R.string.moment_lunch, 12, 15),
    Triple(R.string.moment_afternoon, 15, 18),
    Triple(R.string.moment_evening, 18, 29),
)

/** Shares of the day that add up to exactly 100 (the largest takes the rounding). */
private fun momentShares(hours: List<Int>): List<Int> {
    val sums = Moments.map { (_, from, to) -> (from until to).sumOf { hours[it % 24] } }
    val total = sums.sum()
    if (total <= 0) return List(Moments.size) { 0 }
    val shares = sums.map { (it * 100f / total).roundToIntSafe() }.toMutableList()
    val fix = 100 - shares.sum()
    shares[sums.indexOf(sums.max())] += fix
    return shares
}

private fun Float.roundToIntSafe() = kotlin.math.round(this).toInt()

/**
 * How a day splits: one bar that is the whole day (100%), cut into morning, lunch, afternoon and evening,
 * then the hours as dots. User's choice, 19 dec ("Momenti", with percentages that read as parts of one day).
 */
@Composable
private fun Hours(data: PeriodStats, palette: SorsoPalette) {
    val measurer = rememberTextMeasurer()
    BasicText(stringResource(R.string.section_hours), style = heading(palette))
    Spacer(Modifier.height(4.dp))
    BasicText(stringResource(R.string.hours_sub), style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, color = palette.muted))
    Spacer(Modifier.height(14.dp))
    if (data.busyWindow == null) {
        BasicText(stringResource(R.string.hours_empty), style = body(palette.muted))
        return
    }
    val shares = momentShares(data.hours)
    val tints = listOf(0f, 0.28f, 0.48f, 0.62f).map { androidx.compose.ui.graphics.lerp(palette.streak, palette.background, it) }
    val onTint = listOf(palette.streakContent, palette.streakContent, palette.page, palette.page)
    // The whole day in one bar: the parts touch, so they read as pieces of the same 100%.
    Row(Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(12.dp))) {
        shares.forEachIndexed { i, share ->
            if (share <= 0) return@forEachIndexed
            Box(Modifier.weight(share.toFloat()).fillMaxHeight().background(tints[i]), contentAlignment = Alignment.Center) {
                if (share >= 12) {
                    BasicText("$share%", style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = onTint[i]))
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    BasicText(stringResource(R.string.hours_total_note), style = TextStyle(fontFamily = Bricolage, fontSize = 12.sp, color = palette.muted))
    Spacer(Modifier.height(10.dp))
    Moments.forEachIndexed { i, (name, from, to) ->
        Row(Modifier.fillMaxWidth().height(36.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(tints[i]).border(1.dp, palette.line, RoundedCornerShape(3.dp)))
            Spacer(Modifier.width(12.dp))
            BasicText(stringResource(name), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = palette.page))
            Spacer(Modifier.width(8.dp))
            BasicText("$from–${to % 24}", Modifier.weight(1f), style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, color = palette.muted))
            BasicText(
                stringResource(R.string.moment_share, shares[i]),
                style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, color = palette.muted),
            )
        }
        if (i < Moments.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
    }
    Spacer(Modifier.height(16.dp))
    // Hour by hour: a dot for each hour, bigger the more you drink then.
    val labelStyle = TextStyle(fontFamily = Bricolage, fontSize = 11.sp, color = palette.muted)
    // 6 to 23, then one last dot for the night (midnight until the day closes).
    val hours = (6..24).toList()
    fun valueAt(h: Int) = if (h == 24) (0..5).sumOf { data.hours[it] } else data.hours[h]
    Canvas(Modifier.fillMaxWidth().height(48.dp)) {
        val labelH = 16.dp.toPx()
        val cy = (size.height - labelH) / 2f
        val slot = size.width / hours.size
        val top = hours.maxOf { valueAt(it) }.coerceAtLeast(1)
        drawLine(palette.line, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.dp.toPx())
        hours.forEachIndexed { i, h ->
            val v = valueAt(h)
            val cx = i * slot + slot / 2
            val moment = if (h == 24) Moments.lastIndex else Moments.indexOfFirst { (_, from, to) -> h in from until to }.coerceAtLeast(0)
            if (v > 0) {
                val r = 2.5.dp.toPx() + (slot * 0.42f - 2.5.dp.toPx()) * v / top
                drawCircle(androidx.compose.ui.graphics.lerp(tints[moment], palette.streak, 0.35f), r, Offset(cx, cy))
            }
            if (h in listOf(6, 12, 15, 18, 24)) {
                val layout = measurer.measure(if (h == 24) "0–5" else h.toString(), labelStyle)
                drawText(layout, topLeft = Offset((cx - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width), size.height - layout.size.height))
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    val quiet = data.quietWindow
    if (quiet != null) {
        InsightCard(
            palette,
            filled = false,
            title = stringResource(
                when (quiet.fromHour) {
                    9 -> R.string.quiet_9
                    12 -> R.string.quiet_12
                    else -> R.string.quiet_15
                },
            ),
            body = if (quiet.percent == 0) stringResource(R.string.quiet_body_none, quiet.fromHour, quiet.toHour) else stringResource(R.string.quiet_body, quiet.fromHour, quiet.toHour, quiet.percent),
        )
    } else {
        val busy = data.busyWindow
        InsightCard(
            palette,
            filled = false,
            title = stringResource(R.string.busy_title, busy.fromHour, busy.toHour),
            body = stringResource(R.string.busy_body, busy.percent),
        )
    }
}

/** Six months in squares, Monday on top. Tap a square to read the day. */
@Composable
private fun Year(weeks: List<List<HeatDay>>, palette: SorsoPalette, locale: Locale) {
    val format = remember(locale) { DateTimeFormatter.ofPattern("EEEE d MMMM", locale) }
    var picked by remember(weeks) { mutableStateOf<HeatDay?>(null) }
    BasicText(stringResource(R.string.section_heat), style = heading(palette))
    Spacer(Modifier.height(14.dp))
    val colors = listOf(palette.line, palette.reachedDay.copy(alpha = 0.55f), palette.reachedDay, palette.streak)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(116.dp)
            .pointerInput(weeks) {
                detectTapGestures { p ->
                    val col = (p.x / (size.width / weeks.size)).toInt().coerceIn(0, weeks.lastIndex)
                    val row = (p.y / (size.height / 7f)).toInt().coerceIn(0, 6)
                    picked = weeks[col][row].takeIf { it.known }
                }
            },
    ) {
        val cw = size.width / weeks.size
        val ch = size.height / 7f
        val cell = minOf(cw, ch) * 0.82f
        weeks.forEachIndexed { c, week ->
            week.forEachIndexed { r, d ->
                if (d.future) return@forEachIndexed
                val color = if (d == picked) palette.page else colors[d.level]
                drawRoundRect(color, Offset(c * cw + (cw - cell) / 2, r * ch + (ch - cell) / 2), Size(cell, cell), CornerRadius(cell * 0.22f))
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicText(stringResource(R.string.heat_less), style = TextStyle(fontFamily = Bricolage, fontSize = 12.sp, color = palette.muted))
        Spacer(Modifier.width(6.dp))
        colors.forEach {
            Box(Modifier.padding(horizontal = 2.dp).size(10.dp).clip(RoundedCornerShape(2.dp)).background(it))
        }
        Spacer(Modifier.width(6.dp))
        BasicText(stringResource(R.string.heat_goal), style = TextStyle(fontFamily = Bricolage, fontSize = 12.sp, color = palette.muted))
    }
    Spacer(Modifier.height(8.dp))
    val p = picked
    BasicText(
        if (p != null) stringResource(R.string.bar_tip, format.format(LocalDate.ofEpochDay(p.day)), groupThousands(p.total, locale)) else stringResource(R.string.heat_note),
        style = TextStyle(fontFamily = Bricolage, fontWeight = if (p != null) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp, color = if (p != null) palette.page else palette.muted),
    )
}

/** What was drunk in the period: one bar, then a row per drink with litres and share. */
@Composable
private fun Drinks(data: PeriodStats, palette: SorsoPalette, locale: Locale) {
    BasicText(
        when (data.period) {
            StatsPeriod.Week -> stringResource(R.string.drinks_week)
            StatsPeriod.Month -> stringResource(R.string.drinks_month, monthName(data.to, locale))
            StatsPeriod.Year -> stringResource(R.string.drinks_year)
        },
        style = heading(palette),
    )
    Spacer(Modifier.height(14.dp))
    if (data.drinks.isEmpty()) {
        BasicText(stringResource(R.string.stats_nothing), style = body(palette.muted))
        return
    }
    Row(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp))) {
        data.drinks.forEach { s ->
            Box(Modifier.weight(s.ml.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(drinkColor(s.drink, palette)))
        }
    }
    Spacer(Modifier.height(6.dp))
    data.drinks.forEach { s ->
        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(drinkColor(s.drink, palette)))
            Spacer(Modifier.width(12.dp))
            BasicText(drinkName(s.drink), Modifier.weight(1f), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = palette.page))
            BasicText(stringResource(R.string.liters, liters(s.ml, locale, 1)), style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, color = palette.muted))
            BasicText(
                "${s.percent}%",
                Modifier.width(56.dp),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = palette.page, textAlign = androidx.compose.ui.text.style.TextAlign.End),
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
    }
    Spacer(Modifier.height(14.dp))
    when {
        data.drinks.size == 1 && data.drinks[0].drink == Drink.Water ->
            BasicText(stringResource(R.string.drinks_only_water), style = body(palette.muted))
        data.coffeesPerDay >= 0.5f -> InsightCard(
            palette,
            filled = false,
            title = stringResource(R.string.coffee_per_day, String.format(locale, if (data.coffeesPerDay % 1f < 0.05f) "%.0f" else "%.1f", data.coffeesPerDay)),
            body = null,
        )
    }
}

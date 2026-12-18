package io.github.facciofatica.sorso.data

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/** The three views of the statistics page. */
enum class StatsPeriod { Week, Month, Year }

/** One bar of the period chart: a day (week, month) or a month (year). */
data class PeriodBar(val start: Long, val value: Int, val reached: Boolean, val isToday: Boolean)

/**
 * Everything the statistics page shows for one period. Nulls mean "not enough data yet": the page shows
 * what is missing instead of an empty chart.
 */
data class PeriodStats(
    val period: StatsPeriod,
    val from: Long,
    val to: Long,
    /** Average per day over the closed days the user already had sorso (today only if nothing else). */
    val averageMl: Int?,
    /** Change of [averageMl] from the period before, in percent. */
    val deltaPercent: Int?,
    val bars: List<PeriodBar>,
    val goal: Int,
    val reachedDays: Int,
    val knownDays: Int,
    val bestDayMl: Int?,
    val bestWeekday: DayOfWeek?,
    val bestWeekdayExtraMl: Int,
    /** Closed days with data in the last twelve weeks: the weekday insight needs 14. */
    val weekdayDays: Int,
    /** Usual time the goal is reached (minutes from midnight; past midnight counts as 24:xx). */
    val reachMinute: Int?,
    val reachMinuteBefore: Int?,
    /** Average ml per hour of the day, index 0 = midnight. */
    val hours: List<Int>,
    val quietWindow: HourWindow?,
    val busyWindow: HourWindow?,
    val drinks: List<DrinkShare>,
    val coffeesPerDay: Float,
)

data class HourWindow(val fromHour: Int, val toHour: Int, val percent: Int)

data class DrinkShare(val drink: Drink, val ml: Int, val percent: Int)

/** One square of the year grid. */
data class HeatDay(val day: Long, val total: Int, val goal: Int, val known: Boolean, val future: Boolean = false) {
    /** 0 nothing, 1 under half, 2 under the goal, 3 goal reached. */
    val level: Int get() = when {
        !known || total <= 0 -> 0
        total >= goal -> 3
        total * 2 >= goal -> 2
        else -> 1
    }
}

object Insights {
    const val WEEKDAY_DAYS_NEEDED = 14

    fun period(
        period: StatsPeriod,
        stats: StreakStats,
        sips: List<Sip>,
        dayEndHour: Int,
        zone: ZoneId = ZoneId.systemDefault(),
    ): PeriodStats {
        val today = stats.today
        val todayDate = LocalDate.ofEpochDay(today)
        val first = stats.firstDay
        val (from, prevFrom, prevTo) = when (period) {
            StatsPeriod.Week -> Triple(today - 6, today - 13, today - 7)
            StatsPeriod.Month -> {
                val start = todayDate.withDayOfMonth(1)
                val prev = start.minusMonths(1)
                Triple(start.toEpochDay(), prev.toEpochDay(), start.toEpochDay() - 1)
            }
            StatsPeriod.Year -> Triple(today - 364, today - 729, today - 365)
        }
        fun known(day: Long) = first != null && day >= first
        // Closed days: today is still open unless its goal is already reached.
        fun closed(range: LongRange) = range.filter { known(it) && (it < today || stats.result(it).achieved) }
        fun average(days: List<Long>): Int? = if (days.isEmpty()) null else days.sumOf { stats.result(it).total } / days.size

        val days = closed(from..today)
        val avg = average(days) ?: if (known(today) && stats.todayTotal > 0) stats.todayTotal else null
        val prevDays = closed(prevFrom..prevTo)
        val prevAvg = if (prevDays.size >= 3) average(prevDays) else null
        val delta = if (avg != null && prevAvg != null && prevAvg > 0) ((avg - prevAvg) * 100f / prevAvg).roundToInt() else null

        val bars = when (period) {
            StatsPeriod.Year -> (11 downTo 0).map { back ->
                val start = todayDate.withDayOfMonth(1).minusMonths(back.toLong())
                val end = minOf(start.plusMonths(1).toEpochDay() - 1, today)
                val v = average(closed(start.toEpochDay()..end)) ?: 0
                PeriodBar(start.toEpochDay(), v, v > 0 && v >= goalOn(stats, end), back == 0)
            }
            else -> (from..today).map { d ->
                val r = stats.result(d)
                PeriodBar(d, if (known(d)) r.total else 0, r.achieved, d == today)
            }
        }

        val reached = (from..today).count { known(it) && stats.result(it).achieved }
        // Like the streak page: today counts as a day, reached or not yet.
        val knownCount = (from..today).count { known(it) }
        val best = (from..today).filter { known(it) }.maxOfOrNull { stats.result(it).total }?.takeIf { it > 0 }

        // Weekday: twelve closed weeks, whatever the period, so the answer is steady.
        val weekdayRange = closed(today - 84 until today)
        var bestDow: DayOfWeek? = null
        var extra = 0
        if (weekdayRange.size >= WEEKDAY_DAYS_NEEDED) {
            val byDow = weekdayRange.groupBy { LocalDate.ofEpochDay(it).dayOfWeek }
                .mapValues { (_, d) -> d.sumOf { stats.result(it).total } / d.size }
            val top = byDow.maxByOrNull { it.value }
            if (top != null && byDow.size >= 5) {
                val others = byDow.filterKeys { it != top.key }.values
                val diff = top.value - others.sum() / others.size
                if (diff >= 100) {
                    bestDow = top.key
                    extra = (diff / 50) * 50
                }
            }
        }

        val inPeriod = sips.filter { it.day in from..today }
        val prevSips = sips.filter { it.day in prevFrom..prevTo }
        val hourOf = { s: Sip -> Instant.ofEpochMilli(s.atMillis).atZone(zone).hour }
        val hourDays = inPeriod.map { it.day }.distinct().size.coerceAtLeast(1)
        val hours = IntArray(24).also { h -> inPeriod.forEach { h[hourOf(it)] += it.counted } }.map { it / hourDays }

        // Three-hour windows through the waking day; the quiet one only between 9 and 18.
        val totalDay = hours.sum().coerceAtLeast(1)
        val windows = listOf(6, 9, 12, 15, 18, 21).map { start ->
            HourWindow(start, start + 3, ((start until start + 3).sumOf { hours[it] } * 100f / totalDay).roundToInt())
        }
        val enough = inPeriod.size >= 10
        val quiet = if (enough) windows.filter { it.fromHour in 9..15 }.minByOrNull { it.percent }?.takeIf { it.percent < 15 } else null
        val busy = if (enough) windows.maxByOrNull { it.percent } else null

        val shares = inPeriod.groupBy { Drink.of(it.drink) }.mapValues { (_, l) -> l.sumOf { it.ml } }
        val shareTotal = shares.values.sum().coerceAtLeast(1)
        val drinkShares = shares.map { (d, ml) -> DrinkShare(d, ml, (ml * 100f / shareTotal).roundToInt()) }
            .sortedByDescending { it.ml }
        val sipDays = inPeriod.map { it.day }.distinct().size.coerceAtLeast(1)
        val coffees = inPeriod.count { Drink.of(it.drink) == Drink.Coffee }.toFloat() / sipDays

        return PeriodStats(
            period = period,
            from = from,
            to = today,
            averageMl = avg,
            deltaPercent = delta,
            bars = bars,
            goal = stats.todayGoal,
            reachedDays = reached,
            knownDays = knownCount,
            bestDayMl = best,
            bestWeekday = bestDow,
            bestWeekdayExtraMl = extra,
            weekdayDays = weekdayRange.size,
            reachMinute = reachMinute(inPeriod, stats, dayEndHour, zone),
            reachMinuteBefore = reachMinute(prevSips, stats, dayEndHour, zone),
            hours = hours,
            quietWindow = quiet,
            busyWindow = busy,
            drinks = drinkShares,
            coffeesPerDay = coffees,
        )
    }

    private fun goalOn(stats: StreakStats, day: Long) = stats.result(day).goal

    /** Median clock time at which the running total crossed the goal, over at least three days. */
    private fun reachMinute(sips: List<Sip>, stats: StreakStats, dayEndHour: Int, zone: ZoneId): Int? {
        val times = sips.groupBy { it.day }.mapNotNull { (day, list) ->
            val goal = stats.result(day).goal
            if (goal <= 0) return@mapNotNull null
            var sum = 0
            list.sortedBy { it.atMillis }.firstOrNull { sum += it.counted; sum >= goal }?.let {
                val t = Instant.ofEpochMilli(it.atMillis).atZone(zone)
                val m = t.hour * 60 + t.minute
                if (t.hour < dayEndHour) m + 24 * 60 else m
            }
        }.sorted()
        if (times.size < 3) return null
        return times[times.size / 2]
    }

    /** The last 26 weeks, Monday first, ending with this week. */
    fun year(stats: StreakStats): List<List<HeatDay>> {
        val today = LocalDate.ofEpochDay(stats.today)
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        return (25 downTo 0).map { back ->
            val start = monday.minusWeeks(back.toLong()).toEpochDay()
            (0 until 7).map { i ->
                val d = start + i
                val r = stats.result(d)
                HeatDay(d, r.total, r.goal, stats.firstDay != null && d >= stats.firstDay && d <= stats.today, future = d > stats.today)
            }
        }
    }
}

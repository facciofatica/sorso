package io.github.facciofatica.sorso.data

/** How one day went, judged against the goal that was valid that day. */
data class DayResult(val day: Long, val total: Int, val goal: Int) {
    val achieved: Boolean get() = goal > 0 && total >= goal
    val fraction: Float get() = if (goal <= 0) 0f else (total.toFloat() / goal).coerceIn(0f, 1f)
}

data class StreakStats(
    val today: Long,
    /** Days in a row with the goal reached. Today counts once reached; until then the run up to yesterday stays alive. */
    val current: Int,
    val record: Int,
    /** Days that belong to the current run. */
    val currentDays: Set<Long>,
    val firstDay: Long?,
    /** Over closed days only (today counts once its goal is reached). Null when there is none yet. */
    val averageMl: Int?,
    val successPercent: Int?,
    val todayTotal: Int,
    val todayGoal: Int,
    private val totals: Map<Long, Int>,
    private val goals: List<GoalChange>,
) {
    fun result(day: Long): DayResult = DayResult(day, totals[day] ?: 0, goalOn(goals, day))

    val hasHistory: Boolean get() = record > 0
}

/** Goal valid on [day]: the latest change made on or before it. Days before the first change use the first goal. */
fun goalOn(goals: List<GoalChange>, day: Long): Int {
    if (goals.isEmpty()) return WaterRepository.DEFAULT_GOAL_ML
    return goals.lastOrNull { it.fromDay <= day }?.ml ?: goals.first().ml
}

fun computeStreak(dayTotals: List<DayTotal>, goals: List<GoalChange>, today: Long): StreakStats {
    val sortedGoals = goals.sortedBy { it.fromDay }
    val totals = dayTotals.associate { it.day to it.total }
    fun achieved(day: Long) = (totals[day] ?: 0).let { it > 0 && it >= goalOn(sortedGoals, day) }

    val firstDay = dayTotals.filter { it.total > 0 }.minOfOrNull { it.day }?.coerceAtMost(today)

    var cursor = if (achieved(today)) today else today - 1
    val currentDays = mutableSetOf<Long>()
    while (achieved(cursor)) {
        currentDays += cursor
        cursor--
    }

    var record = 0
    var run = 0
    var sum = 0L
    var reached = 0
    var count = 0
    if (firstDay != null) {
        for (day in firstDay..today) {
            if (achieved(day)) {
                run++
                reached++
                record = maxOf(record, run)
            } else {
                run = 0
            }
            sum += totals[day] ?: 0
            count++
        }
    }
    // Today is still open: leave it out of the average and success rate until it is reached.
    val closedCount = if (firstDay != null && !achieved(today)) count - 1 else count
    val closedSum = if (closedCount < count) sum - (totals[today] ?: 0) else sum
    return StreakStats(
        today = today,
        current = currentDays.size,
        record = record,
        currentDays = currentDays,
        firstDay = firstDay,
        averageMl = if (closedCount <= 0) null else (closedSum / closedCount).toInt(),
        successPercent = if (closedCount <= 0) null else Math.round(reached * 100f / closedCount),
        todayTotal = totals[today] ?: 0,
        todayGoal = goalOn(sortedGoals, today),
        totals = totals,
        goals = sortedGoals,
    )
}

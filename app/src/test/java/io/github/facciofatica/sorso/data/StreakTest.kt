package io.github.facciofatica.sorso.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    private fun days(vararg pairs: Pair<Long, Int>) = pairs.map { DayTotal(it.first, it.second) }

    @Test
    fun runUpToYesterdayStaysAliveUntilTodayIsReached() {
        val s = computeStreak(days(1L to 2000, 2L to 2100, 3L to 500), listOf(GoalChange(0, 2000)), today = 3)
        assertEquals(2, s.current)
        assertEquals(2, s.record)
    }

    @Test
    fun todayCountsOnceReached() {
        val s = computeStreak(days(1L to 2000, 2L to 2000, 3L to 2000), emptyList(), today = 3)
        assertEquals(3, s.current)
    }

    @Test
    fun missedDayResetsButRecordStays() {
        val s = computeStreak(days(1L to 2000, 2L to 2000, 3L to 2000, 5L to 2000), emptyList(), today = 6)
        assertEquals(1, s.current)
        assertEquals(3, s.record)
    }

    @Test
    fun eachDayUsesItsOwnGoal() {
        // Goal raised to 2500 on day 3: 2000 on day 2 still counts, on day 3 it does not.
        val goals = listOf(GoalChange(0, 2000), GoalChange(3, 2500))
        val s = computeStreak(days(1L to 2000, 2L to 2000, 3L to 2000), goals, today = 3)
        assertEquals(2, s.current)
        assertEquals(2500, s.todayGoal)
    }

    @Test
    fun averageAndSuccessLeaveOpenDayOut() {
        val s = computeStreak(days(1L to 2000, 2L to 1000, 3L to 100), emptyList(), today = 3)
        assertEquals(1500, s.averageMl)
        assertEquals(50, s.successPercent)
    }

    @Test
    fun noClosedDayYetMeansNoAverage() {
        val s = computeStreak(days(3L to 700), emptyList(), today = 3)
        assertEquals(null, s.averageMl)
        assertEquals(0, s.record)
    }
}

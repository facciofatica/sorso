package io.github.facciofatica.sorso.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WaterRepository(private val dao: SorsoDao) {
    fun totalFor(day: Long): Flow<Int> = dao.totalFor(day)

    fun sipsFor(day: Long): Flow<List<Sip>> = dao.sipsFor(day)

    fun goalFor(day: Long): Flow<Int> = dao.goalFor(day).map { it ?: DEFAULT_GOAL_ML }

    fun dayTotals(): Flow<List<DayTotal>> = dao.dayTotals()

    fun goals(): Flow<List<GoalChange>> = dao.goals()

    /** The new goal counts from [fromDay] on; earlier days keep the goal they had. */
    suspend fun setGoal(ml: Int, fromDay: Long) = dao.setGoal(GoalChange(fromDay, ml))

    suspend fun add(ml: Int, atMillis: Long, day: Long): Long =
        dao.insert(Sip(atMillis = atMillis, day = day, ml = ml))

    suspend fun remove(id: Long) = dao.delete(id)

    companion object {
        const val DEFAULT_GOAL_ML = 2000
    }
}

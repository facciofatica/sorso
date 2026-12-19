package io.github.facciofatica.sorso.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WaterRepository(private val dao: SorsoDao) {
    fun totalFor(day: Long): Flow<Int> = dao.totalFor(day)

    fun sipsFor(day: Long): Flow<List<Sip>> = dao.sipsFor(day)

    fun goalFor(day: Long): Flow<Int> = dao.goals().map { goalOn(it, day) }

    fun dayTotals(): Flow<List<DayTotal>> = dao.dayTotals()

    fun goals(): Flow<List<GoalChange>> = dao.goals()

    /** The new goal counts from [fromDay] on; earlier days keep the goal they had. */
    suspend fun setGoal(ml: Int, fromDay: Long) = dao.setGoal(GoalChange(fromDay, ml))

    suspend fun add(ml: Int, atMillis: Long, day: Long, drink: Drink = Drink.Water, realHydration: Boolean = false): Long =
        dao.insert(Sip(atMillis = atMillis, day = day, ml = ml, drink = drink.key, counted = drink.counted(ml, realHydration)))

    fun sipsSince(fromDay: Long): Flow<List<Sip>> = dao.sipsSince(fromDay)

    suspend fun remove(id: Long) = dao.delete(id)

    suspend fun lastSipAt(): Long? = dao.lastSipAt()

    suspend fun exportAll(): Backup.Data = Backup.Data(dao.allSips(), dao.allGoals(), dao.allCustomDrinks())

    suspend fun replaceAll(data: Backup.Data) = dao.replaceAll(data.sips, data.goals, data.drinks)

    fun customDrinks(): Flow<List<CustomDrink>> = dao.customDrinks()

    /** New or changed custom drink; returns its id. */
    suspend fun saveCustomDrink(drink: CustomDrink): Long = dao.saveCustomDrink(drink)

    companion object {
        const val DEFAULT_GOAL_ML = 2000
    }
}

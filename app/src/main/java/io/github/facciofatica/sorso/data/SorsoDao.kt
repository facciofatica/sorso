package io.github.facciofatica.sorso.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SorsoDao {
    @Insert
    suspend fun insert(sip: Sip): Long

    @Query("DELETE FROM sips WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(SUM(counted), 0) FROM sips WHERE day = :day")
    fun totalFor(day: Long): Flow<Int>

    @Query("SELECT * FROM sips WHERE day = :day ORDER BY atMillis DESC")
    fun sipsFor(day: Long): Flow<List<Sip>>

    @Query("SELECT ml FROM goals WHERE fromDay <= :day ORDER BY fromDay DESC LIMIT 1")
    fun goalFor(day: Long): Flow<Int?>

    @Query("SELECT day, SUM(counted) AS total FROM sips GROUP BY day ORDER BY day")
    fun dayTotals(): Flow<List<DayTotal>>

    @Query("SELECT * FROM goals ORDER BY fromDay")
    fun goals(): Flow<List<GoalChange>>

    /** For the statistics: every sip from [fromDay] on (a year is a few thousand rows). */
    @Query("SELECT * FROM sips WHERE day >= :fromDay ORDER BY atMillis")
    fun sipsSince(fromDay: Long): Flow<List<Sip>>

    @Query("SELECT * FROM custom_drinks ORDER BY id")
    fun customDrinks(): Flow<List<CustomDrink>>

    @Query("SELECT * FROM custom_drinks ORDER BY id")
    suspend fun allCustomDrinks(): List<CustomDrink>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCustomDrink(drink: CustomDrink): Long

    @Query("DELETE FROM custom_drinks")
    suspend fun deleteAllCustomDrinks()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomDrinks(drinks: List<CustomDrink>)

    @Query("SELECT MAX(atMillis) FROM sips")
    suspend fun lastSipAt(): Long?

    @Query("SELECT * FROM sips ORDER BY atMillis")
    suspend fun allSips(): List<Sip>

    @Query("SELECT * FROM goals ORDER BY fromDay")
    suspend fun allGoals(): List<GoalChange>

    @Query("DELETE FROM sips")
    suspend fun deleteAllSips()

    @Query("DELETE FROM goals")
    suspend fun deleteAllGoals()

    @Insert
    suspend fun insertSips(sips: List<Sip>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalChange>)

    /** Import: the file replaces everything, in one step. */
    @Transaction
    suspend fun replaceAll(sips: List<Sip>, goals: List<GoalChange>, drinks: List<CustomDrink>) {
        deleteAllSips()
        deleteAllGoals()
        deleteAllCustomDrinks()
        insertSips(sips)
        insertGoals(goals)
        insertCustomDrinks(drinks)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setGoal(change: GoalChange)
}

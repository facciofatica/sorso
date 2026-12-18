package io.github.facciofatica.sorso.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SorsoDao {
    @Insert
    suspend fun insert(sip: Sip): Long

    @Query("DELETE FROM sips WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(SUM(ml), 0) FROM sips WHERE day = :day")
    fun totalFor(day: Long): Flow<Int>

    @Query("SELECT * FROM sips WHERE day = :day ORDER BY atMillis DESC")
    fun sipsFor(day: Long): Flow<List<Sip>>

    @Query("SELECT ml FROM goals WHERE fromDay <= :day ORDER BY fromDay DESC LIMIT 1")
    fun goalFor(day: Long): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setGoal(change: GoalChange)
}

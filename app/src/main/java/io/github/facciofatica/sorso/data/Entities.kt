package io.github.facciofatica.sorso.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** One drink. [day] is the logical day (epoch day), which ends at the day-end hour, not at midnight. */
@Entity(tableName = "sips", indices = [Index("day")])
data class Sip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val atMillis: Long,
    val day: Long,
    val ml: Int,
    /** A [Drink] key; older rows are water. */
    @androidx.room.ColumnInfo(defaultValue = "water") val drink: String = Drink.Water.key,
)

/** The daily goal valid from [fromDay] on. Keeping the history lets the streak use the goal of each day. */
@Entity(tableName = "goals")
data class GoalChange(
    @PrimaryKey val fromDay: Long,
    val ml: Int,
)

/** Sum of one logical day. */
data class DayTotal(val day: Long, val total: Int)

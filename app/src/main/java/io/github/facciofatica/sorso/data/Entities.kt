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
    /** What the sip adds to the day: [ml], or less with "Idratazione reale". Fixed when the sip is added. */
    @androidx.room.ColumnInfo(defaultValue = "0") val counted: Int = ml,
)

/** A drink the user made: shown with its name and colour; [hydration] is how much of it counts (percent). */
@Entity(tableName = "custom_drinks")
data class CustomDrink(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: Long,
    val hydration: Int,
    val sizeMl: Int,
    /** Deleted: gone from the picker, but its past sips keep its name. */
    val archived: Boolean = false,
)

/** One drink's share of a period. */
data class DrinkTotal(val drink: String, val ml: Int)

/** The daily goal valid from [fromDay] on. Keeping the history lets the streak use the goal of each day. */
@Entity(tableName = "goals")
data class GoalChange(
    @PrimaryKey val fromDay: Long,
    val ml: Int,
)

/** Sum of one logical day. */
data class DayTotal(val day: Long, val total: Int)

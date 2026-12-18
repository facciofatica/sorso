package io.github.facciofatica.sorso.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** The day closes at [dayEndHour] (3:00 by default), so a glass at 1:30 still counts for the evening before. */
class DayClock(private val dayEndHour: Int = DEFAULT_DAY_END_HOUR) {
    fun today(now: LocalDateTime = LocalDateTime.now()): LocalDate =
        now.minusHours(dayEndHour.toLong()).toLocalDate()

    fun dayOf(millis: Long): Long =
        today(LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(millis), ZoneId.systemDefault())).toEpochDay()

    /** Emits the current logical day, and again when it changes. */
    fun days(): Flow<LocalDate> = flow {
        while (true) {
            emit(today())
            delay(30_000)
        }
    }.distinctUntilChanged()

    companion object {
        const val DEFAULT_DAY_END_HOUR = 3
    }
}

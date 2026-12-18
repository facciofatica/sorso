package io.github.facciofatica.sorso.reminders

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderSchedulerTest {
    @Test
    fun beforeWindowGoesToFirstSlot() {
        assertEquals(LocalDateTime.of(2026, 12, 18, 9, 0), ReminderScheduler.nextSlot(LocalDateTime.of(2026, 12, 18, 7, 30), 9, 21))
    }

    @Test
    fun insideWindowGoesToNextTwoHourSlot() {
        assertEquals(LocalDateTime.of(2026, 12, 18, 13, 0), ReminderScheduler.nextSlot(LocalDateTime.of(2026, 12, 18, 11, 0), 9, 21))
    }

    @Test
    fun afterWindowGoesToTomorrow() {
        assertEquals(LocalDateTime.of(2026, 12, 19, 9, 0), ReminderScheduler.nextSlot(LocalDateTime.of(2026, 12, 18, 21, 5), 9, 21))
    }
}

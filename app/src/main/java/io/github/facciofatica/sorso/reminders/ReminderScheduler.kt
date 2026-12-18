package io.github.facciofatica.sorso.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import io.github.facciofatica.sorso.data.Settings
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Gentle reminders: one every 2 hours (Sostenitore: 1, 1½ or 3 hours) inside the chosen window.
 * Inexact alarms only, so no extra permission is needed.
 */
object ReminderScheduler {
    const val SNOOZE_MINUTES = 30L
    private const val REQUEST = 1

    /** First reminder strictly after [now]: from, from+every, … up to the end of the window, else tomorrow. */
    fun nextSlot(now: LocalDateTime, from: Int, to: Int, everyMinutes: Int = 120): LocalDateTime {
        val today = now.toLocalDate()
        var minute = from * 60
        while (minute <= to * 60) {
            val slot = today.atTime(minute / 60, minute % 60)
            if (slot.isAfter(now)) return slot
            minute += everyMinutes
        }
        return today.plusDays(1).atTime(from, 0)
    }

    fun reschedule(context: Context, settings: Settings) {
        cancel(context)
        if (!settings.remindersOn) return
        val at = nextSlot(LocalDateTime.now(), settings.reminderFrom, settings.reminderTo, settings.reminderEvery)
        setAlarm(context, at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
    }

    fun snooze(context: Context) {
        cancel(context)
        setAlarm(context, System.currentTimeMillis() + SNOOZE_MINUTES * 60_000)
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
    }

    private fun setAlarm(context: Context, atMillis: Long) {
        context.getSystemService(AlarmManager::class.java)
            ?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        REQUEST,
        Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_FIRE),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

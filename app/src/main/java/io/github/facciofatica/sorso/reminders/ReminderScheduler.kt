package io.github.facciofatica.sorso.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import io.github.facciofatica.sorso.data.Settings
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Gentle reminders: one every [INTERVAL_HOURS] hours inside the chosen window.
 * Inexact alarms only, so no extra permission is needed.
 */
object ReminderScheduler {
    const val INTERVAL_HOURS = 2
    const val SNOOZE_MINUTES = 30L
    private const val REQUEST = 1

    /** First reminder strictly after [now]: from, from+2h, … up to the end of the window, else tomorrow. */
    fun nextSlot(now: LocalDateTime, from: Int, to: Int): LocalDateTime {
        val today = now.toLocalDate()
        var hour = from
        while (hour <= to) {
            val slot = today.atTime(hour, 0)
            if (slot.isAfter(now)) return slot
            hour += INTERVAL_HOURS
        }
        return today.plusDays(1).atTime(from, 0)
    }

    fun reschedule(context: Context, settings: Settings) {
        cancel(context)
        if (!settings.remindersOn) return
        val at = nextSlot(LocalDateTime.now(), settings.reminderFrom, settings.reminderTo)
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

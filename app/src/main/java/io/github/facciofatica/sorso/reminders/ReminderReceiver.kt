package io.github.facciofatica.sorso.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.github.facciofatica.sorso.MainActivity
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.SorsoApp
import io.github.facciofatica.sorso.data.DayClock
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.widget.SorsoWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as SorsoApp
        val pending = goAsync()
        scope.launch {
            try {
                when (intent.action) {
                    ACTION_FIRE -> fire(app)
                    ACTION_ADD -> {
                        NotificationManagerCompat.from(app).cancel(NOTIFICATION_ID)
                        val settings = app.settings.current()
                        val now = System.currentTimeMillis()
                        app.repository.add(settings.mainFormat, now, DayClock(settings.dayEndHour).dayOf(now), settings.mainDrink, settings.realHydration)
                        SorsoWidgets.refresh(app)
                    }
                    ACTION_LATER -> {
                        NotificationManagerCompat.from(app).cancel(NOTIFICATION_ID)
                        ReminderScheduler.snooze(app)
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun fire(app: SorsoApp) {
        val settings = app.settings.current()
        // Plan the next one first, whatever happens with this one.
        ReminderScheduler.reschedule(app, settings)
        if (!settings.remindersOn) return
        val day = DayClock(settings.dayEndHour).today().toEpochDay()
        val total = app.repository.totalFor(day).first()
        val goal = app.repository.goalFor(day).first()
        if (total >= goal) return
        val last = app.repository.lastSipAt()
        if (settings.skipIfRecent && last != null && System.currentTimeMillis() - last < settings.reminderEvery * 30_000L) return
        notify(app, total, goal, settings.mainFormat, settings.reminderEvery)
    }

    private fun notify(context: Context, total: Int, goal: Int, mainFormat: Int, everyMinutes: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        ensureChannel(context)
        val locale = Locale.getDefault()
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2340E8.toInt())
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(
                context.getString(R.string.reminder_text, groupThousands(total, locale), groupThousands(goal - total, locale)),
            )
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // nothing private in it
            // The day's level as a bar, the notification's own little glass.
            .setProgress(goal, total.coerceAtMost(goal), false)
            .setOnlyAlertOnce(true)
            // A reminder that nobody saw is stale by the next one.
            .setTimeoutAfter(everyMinutes * 60_000L)
            .addAction(0, context.getString(R.string.added, mainFormat), action(context, ACTION_ADD))
            .addAction(0, context.getString(R.string.reminder_later), action(context, ACTION_LATER))
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun action(context: Context, action: String): PendingIntent = PendingIntent.getBroadcast(
        context,
        action.hashCode(),
        Intent(context, ReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Gentle on purpose: no sound, one short buzz. The user can change it in Android settings. */
    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.deleteNotificationChannel(OLD_CHANNEL_ID)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.reminder_channel_desc)
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 60)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_FIRE = "io.github.facciofatica.sorso.REMINDER_FIRE"
        const val ACTION_ADD = "io.github.facciofatica.sorso.REMINDER_ADD"
        const val ACTION_LATER = "io.github.facciofatica.sorso.REMINDER_LATER"
        private const val CHANNEL_ID = "gentle_reminders"
        private const val OLD_CHANNEL_ID = "reminders"
        private const val NOTIFICATION_ID = 1
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
}

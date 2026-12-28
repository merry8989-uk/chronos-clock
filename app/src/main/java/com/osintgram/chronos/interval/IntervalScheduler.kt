package com.osintgram.chronos.interval

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.osintgram.chronos.MainActivity
import com.osintgram.chronos.R
import com.osintgram.chronos.diagnostics.DiagnosticsLogger

/**
 * Arms the next interval reminder and posts the notification when it fires.
 *
 * `setRepeating` is inexact on modern Android, so the reminder chains itself:
 * every time one fires the receiver arms the next one exactly. Exact alarms
 * need the permission on Android 12+; without it the alarm is still set, just
 * with the system allowed to move it — and the screen says so.
 */
object IntervalScheduler {

    const val ACTION_INTERVAL = "com.osintgram.chronos.interval.FIRE"
    const val CHANNEL_ID = "chronos_interval"
    private const val REQUEST = 8101
    private const val NOTIFICATION_ID = 8101

    fun requestCode(): Int = REQUEST

    /** Arms the next reminder from the stored config; cancels when it is off. */
    fun sync(context: Context) {
        val config = IntervalStore.load(context)
        if (!config.enabled || !config.isValid) {
            cancel(context)
            return
        }
        scheduleNext(context, config)
    }

    fun scheduleNext(context: Context, config: IntervalConfig) {
        val trigger = IntervalLogic.nextTrigger(System.currentTimeMillis(), config) ?: run {
            cancel(context)
            return
        }
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST,
            Intent(context, IntervalReceiver::class.java).setAction(ACTION_INTERVAL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
            if (exact) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            }
            DiagnosticsLogger.log(
                "Interval",
                "Next reminder armed for ${IntervalLogic.clock(
                    java.time.Instant.ofEpochMilli(trigger)
                        .atZone(java.time.ZoneId.systemDefault()).hour,
                    java.time.Instant.ofEpochMilli(trigger)
                        .atZone(java.time.ZoneId.systemDefault()).minute,
                )} (exact=$exact, every ${config.intervalMinutes} min)",
            )
        }.onFailure {
            DiagnosticsLogger.log(
                "Interval",
                "Could not arm the reminder (${it.javaClass.simpleName}: ${it.message})",
            )
        }
    }

    fun cancel(context: Context) {
        runCatching {
            val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pending = PendingIntent.getBroadcast(
                context,
                REQUEST,
                Intent(context, IntervalReceiver::class.java).setAction(ACTION_INTERVAL),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            manager.cancel(pending)
            pending.cancel()
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Interval reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "Repeating reminders every few minutes inside a time window" },
        )
    }

    /** Posts one reminder. Used by the receiver and by the screen's test button. */
    fun showReminder(context: Context, config: IntervalConfig, test: Boolean = false) {
        ensureChannel(context)
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(if (test) "Test reminder" else "Interval reminder")
            .setContentText(config.label)
            .setSubText("Every ${config.intervalMinutes} min · ${IntervalLogic.windowLabel(config)}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.notify(if (test) NOTIFICATION_ID + 1 else NOTIFICATION_ID, notification)
        }.onFailure {
            DiagnosticsLogger.log("Interval", "Could not post the reminder: ${it.message}")
        }
    }
}

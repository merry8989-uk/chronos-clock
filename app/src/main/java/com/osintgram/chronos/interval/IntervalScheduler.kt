package com.osintgram.chronos.interval

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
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
    // A channel's sound is fixed the moment it is created, so the first build's
    // channel (created with no tone of its own) is retired and this one names
    // the alarm tone it wants.
    const val CHANNEL_ID = "chronos_interval_v2"
    private const val LEGACY_CHANNEL_ID = "chronos_interval"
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
        // The old channel had no tone of its own and cannot be changed, so it is
        // deleted: a reminder that only shows a notification is not a reminder.
        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Interval reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Repeating reminders every few minutes inside a time window"
                // The alarm stream, not the notification stream: a reminder that
                // has to be noticed uses the loud one, and it rings even when the
                // phone's notification sound is set to silent.
                setSound(ringtoneUri(), alarmAttributes())
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300)
            },
        )
    }

    private fun ringtoneUri() = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

    private fun alarmAttributes() = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    /**
     * Plays the reminder tone directly, so the sound does not depend on how the
     * phone's notification channel happens to be set.
     */
    private fun playTone(context: Context) {
        runCatching {
            val ringtone = RingtoneManager.getRingtone(context, ringtoneUri()) ?: return
            ringtone.audioAttributes = alarmAttributes()
            ringtone.play()
        }.onFailure {
            DiagnosticsLogger.log("Interval", "Could not play the reminder tone: ${it.message}")
        }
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
            // Pre-Android 8 has no channel, so the tone is set on the notification too.
            .setSound(ringtoneUri())
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.notify(if (test) NOTIFICATION_ID + 1 else NOTIFICATION_ID, notification)
        }.onFailure {
            DiagnosticsLogger.log("Interval", "Could not post the reminder: ${it.message}")
        }
        playTone(context)
    }
}

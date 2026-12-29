package com.osintgram.chronos.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.osintgram.chronos.data.AlarmStore
import com.osintgram.chronos.diagnostics.DiagnosticsLogger

/**
 * Re-arms every enabled alarm after a reboot, app update, clock change or
 * timezone change — AlarmManager forgets all of its alarms otherwise.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            // Android 14: the user can grant "Alarms & reminders" later. Without
            // this, alarms already scheduled inexactly stay inexact until the
            // next app launch.
            android.app.AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
            -> {
                DiagnosticsLogger.log("BootReceiver", "Re-arming after ${intent.action}")
                // AlarmManager forgets everything on a reboot: alarms, the
                // bedtime window and the widget minute tick all have to be armed
                // again, or the clock widgets sit frozen until they are touched.
                AlarmScheduler.rescheduleAll(context)
                com.osintgram.chronos.bedtime.BedtimeScheduler.reschedule(context)
                com.osintgram.chronos.widget.WidgetUpdater.scheduleMinuteTicks(context)
                com.osintgram.chronos.keepalive.KeepAliveService.sync(context)
                com.osintgram.chronos.tasks.TaskReminders.rescheduleAll(context)
                com.osintgram.chronos.interval.IntervalScheduler.sync(context)
                // Touch the store so a fresh install also seeds defaults.
                AlarmStore.all()
            }
        }
    }
}

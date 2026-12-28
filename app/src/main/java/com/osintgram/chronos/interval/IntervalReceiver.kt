package com.osintgram.chronos.interval

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.osintgram.chronos.diagnostics.DiagnosticsLogger

/**
 * One reminder firing: show it, then arm the next one.
 *
 * The config is read from the store rather than from intent extras so a
 * reminder can never fire with a stale copy of settings the user has since
 * changed.
 */
class IntervalReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != IntervalScheduler.ACTION_INTERVAL) return
        val config = IntervalStore.load(context)
        if (!config.enabled) {
            DiagnosticsLogger.log("Interval", "Reminder fired while off; ignoring")
            return
        }
        DiagnosticsLogger.log("Interval", "Reminder fired: '${config.label}' every ${config.intervalMinutes} min")
        IntervalScheduler.showReminder(context, config)
        IntervalScheduler.scheduleNext(context, config)
    }
}

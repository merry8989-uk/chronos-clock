package com.osintgram.chronos.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.osintgram.chronos.diagnostics.DiagnosticsLogger

/**
 * The timer's end, delivered by AlarmManager rather than by a coroutine.
 *
 * A coroutine `delay` does not run while the phone is in deep sleep, so a timer
 * that relied on it finished late — sometimes only when the phone was picked
 * up. This receiver is the thing that actually ends the timer, and it starts the
 * service so the sound, the vibration and the notification happen even if the
 * process was gone.
 */
class TimerFinishReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_TIMER_FINISHED) return
        DiagnosticsLogger.log("TimerService", "Finish alarm delivered by the system")
        // TimerEngine keeps its end in elapsedRealtime, so a timer that was
        // paused or reset in the meantime is simply not finished any more.
        TimerEngine.tick()
        val state = TimerEngine.state.value
        if (!state.finished) {
            DiagnosticsLogger.log(
                "TimerService",
                "Finish alarm ignored: timer is not finished (running=${state.running}, " +
                    "remaining=${state.remainingMs / 1000}s)",
            )
            return
        }
        val service = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_START
        }
        runCatching { ContextCompat.startForegroundService(context, service) }
            .onFailure {
                DiagnosticsLogger.log("TimerService", "Could not start the timer service: ${it.message}")
            }
    }

    companion object {
        const val ACTION_TIMER_FINISHED = "com.osintgram.chronos.timer.FINISHED"
    }
}

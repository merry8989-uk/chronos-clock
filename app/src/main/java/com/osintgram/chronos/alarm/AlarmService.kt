package com.osintgram.chronos.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.osintgram.chronos.MainActivity
import com.osintgram.chronos.R
import com.osintgram.chronos.data.Alarm
import com.osintgram.chronos.data.AlarmStore
import com.osintgram.chronos.data.Settings
import com.osintgram.chronos.diagnostics.DiagnosticsLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Owns the ringing state: plays the alarm tone (with optional volume ramp),
 * vibrates, shows the full-screen notification and launches [RingActivity].
 */
class AlarmService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var rampJob: Job? = null
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private var alarmId: Long = -1L
    private var snoozeCount: Int = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Take the id from the intent when it carries one, so Stop and Snooze
        // work on a freshly created service instance as well as the ringing one.
        intent?.getLongExtra(EXTRA_ALARM_ID, -1L)?.let { if (it >= 0L) alarmId = it }
        intent?.getIntExtra(EXTRA_SNOOZE_COUNT, 0)?.let { snoozeCount = it }
        when (intent?.action) {
            ACTION_STOP -> {
                val alarm = AlarmStore.byId(alarmId)
                stopRinging()
                alarm?.let { finishAlarm(it) }
                return START_NOT_STICKY
            }
            ACTION_SNOOZE -> {
                snooze()
                return START_NOT_STICKY
            }
            else -> {
                alarmId = intent?.getLongExtra(EXTRA_ALARM_ID, -1L) ?: -1L
                snoozeCount = intent?.getIntExtra(EXTRA_SNOOZE_COUNT, 0) ?: 0
                val alarm = AlarmStore.byId(alarmId)
                if (alarm == null) {
                    DiagnosticsLogger.log("AlarmService", "No alarm $alarmId to ring")
                    stopSelf()
                    return START_NOT_STICKY
                }
                startForeground(NOTIFICATION_ID, buildNotification(alarm, snoozeCount))
                warnIfFullScreenBlocked()
                startRinging(alarm)
            }
        }
        return START_STICKY
    }

    private fun startRinging(alarm: Alarm) {
        DiagnosticsLogger.log("AlarmService", "Ringing alarm ${alarm.id} '${alarm.label}'")

        // A foreground service is not a guarantee that the CPU stays awake, and
        // an alarm that rings on a sleeping phone is the one thing that must
        // never fail. The lock is held only while ringing, and it times out on
        // its own if this service is ever killed without cleaning up.
        acquireWakeLock()

        val uri: Uri = alarm.soundUri?.let(Uri::parse)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        runCatching {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(this@AlarmService, uri)
                isLooping = true
                prepare()
                val target = AlarmScheduler.targetVolume()
                val start = if (alarm.volumeRamp) 0.08f else target
                setVolume(start, start)
                start()
            }
            if (alarm.volumeRamp) startVolumeRamp(target = AlarmScheduler.targetVolume())
        }.onFailure {
            DiagnosticsLogger.log("AlarmService", "Could not play alarm sound: ${it.message}")
        }

        if (alarm.vibrate) startVibration()

        if (Settings.fullScreenAlarm.value) {
            runCatching {
                startActivity(
                    Intent(this, RingActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        putExtra(RingActivity.EXTRA_ALARM_ID, alarm.id)
                        putExtra(RingActivity.EXTRA_SNOOZE_COUNT, snoozeCount)
                    },
                )
            }.onFailure {
                DiagnosticsLogger.log("AlarmService", "Full-screen launch failed: ${it.message}")
            }
        }
    }

    private fun startVolumeRamp(target: Float) {
        rampJob?.cancel()
        rampJob = scope.launch {
            var volume = 0.08f
            while (volume < target) {
                delay(700)
                volume = (volume + 0.06f).coerceAtMost(target)
                runCatching { player?.setVolume(volume, volume) }
            }
        }
    }

    private fun startVibration() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val pattern = longArrayOf(0, 700, 500, 700, 500)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(pattern, 1))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(pattern, 1)
        }
    }

    private fun snooze() {
        val alarm = AlarmStore.byId(alarmId)
        stopRinging()
        if (alarm == null) return
        val limit = Settings.snoozeLimit.value
        if (snoozeCount >= limit) {
            DiagnosticsLogger.log("AlarmService", "Snooze limit ($limit) reached — dismissing")
            finishAlarm(alarm)
            return
        }
        AlarmScheduler.snooze(this, alarm, alarm.snoozeMinutes, snoozeCount + 1)
    }

    /** Called when the user dismisses, or when the snooze limit runs out. */
    private fun finishAlarm(alarm: Alarm) {
        if (alarm.repeatDays.isEmpty() && alarm.deleteAfterRing) {
            AlarmStore.delete(alarm.id)
        } else if (alarm.enabled) {
            AlarmScheduler.schedule(this, alarm)
        }
    }

    private fun stopRinging() {
        releaseWakeLock()
        rampJob?.cancel()
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
        runCatching { vibrator?.cancel() }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(alarm: Alarm, snoozeCount: Int): Notification {
        val use24 = Settings.use24Hour.value
        val title = if (alarm.label.isBlank()) "Alarm" else alarm.label
        val time = "${alarm.timeText(use24)} ${alarm.meridiem(use24)}".trim()

        val fullScreen = PendingIntent.getActivity(
            this,
            alarm.id.toInt(),
            Intent(this, RingActivity::class.java).apply {
                putExtra(RingActivity.EXTRA_ALARM_ID, alarm.id)
                putExtra(RingActivity.EXTRA_SNOOZE_COUNT, snoozeCount)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        // Both actions carry the alarm id: if the service was recreated between
        // the ring and the tap, the instance no longer remembers which alarm it
        // was ringing, and Snooze/Dismiss would do nothing.
        val snoozeIntent = PendingIntent.getService(
            this,
            2000 + alarm.id.toInt(),
            Intent(this, AlarmService::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_ALARM_ID, alarm.id)
                putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val dismissIntent = PendingIntent.getService(
            this,
            3000 + alarm.id.toInt(),
            Intent(this, AlarmService::class.java).apply {
                action = ACTION_STOP
                putExtra(EXTRA_ALARM_ID, alarm.id)
                putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText("$time — alarm ringing")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreen, true)
            .setContentIntent(fullScreen)
            .setSilent(true)
            .addAction(0, "Snooze ${alarm.snoozeMinutes} min", snoozeIntent)
            .addAction(0, "Dismiss", dismissIntent)
            .build()
    }

    /**
     * Holds the CPU awake while the alarm rings.
     *
     * The timeout is a safety net, not the mechanism: [stopRinging] releases the
     * lock immediately. Without this, a phone that has been asleep for hours can
     * delay the tone and the ring screen by minutes.
     */
    private fun acquireWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) return
            val power = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = power.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "chronos:alarm-ringing",
            ).apply {
                setReferenceCounted(false)
                acquire(WAKE_LOCK_TIMEOUT_MS)
            }
            DiagnosticsLogger.log("AlarmService", "Wake lock held for the ring")
        }.onFailure {
            DiagnosticsLogger.log(
                "AlarmService",
                "Could not hold a wake lock (${it.javaClass.simpleName}: ${it.message})",
            )
        }
    }

    /**
     * Android 14 lets the user refuse the full-screen alarm screen, and the app
     * is not told except through this check. Without it the alarm would ring
     * with only a notification and no way to dismiss it from a locked screen,
     * which looks exactly like "the alarm did not work".
     */
    private fun warnIfFullScreenBlocked() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (!manager.canUseFullScreenIntent()) {
            DiagnosticsLogger.log(
                "AlarmService",
                "Full-screen alarm is blocked by the system (Android 14+); the ring screen " +
                    "will not appear over the lock screen until it is allowed in Settings",
            )
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Alarm ringing",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Shown while an alarm is ringing"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
        }
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        rampJob?.cancel()
        scope.cancel()
        runCatching {
            player?.release()
        }
        player = null
        super.onDestroy()
    }

    companion object {
        /** Long enough for any snooze chain; short enough that a killed service cannot leak it. */
        private const val WAKE_LOCK_TIMEOUT_MS = 30 * 60 * 1000L
        const val CHANNEL_ID = "chronos_alarm_ringing"
        const val NOTIFICATION_ID = 4201
        const val ACTION_START = "com.osintgram.chronos.alarm.START"
        const val ACTION_STOP = "com.osintgram.chronos.alarm.STOP"
        const val ACTION_SNOOZE = "com.osintgram.chronos.alarm.SNOOZE"
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_SNOOZE_COUNT = "snooze_count"

        /** Used by the ring screen to silence the alarm and close everything. */
        fun dismiss(context: Context) {
            context.startService(
                Intent(context, AlarmService::class.java).apply { action = ACTION_STOP },
            )
        }

        fun requestSnooze(context: Context) {
            context.startService(
                Intent(context, AlarmService::class.java).apply { action = ACTION_SNOOZE },
            )
        }

        fun ringtoneTitle(context: Context, uriString: String?): String {
            val uri = uriString?.let(Uri::parse)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: return "Default alarm sound"
            val ringtone = RingtoneManager.getRingtone(context, uri)
            return ringtone?.getTitle(context) ?: "Default alarm sound"
        }

        fun systemAlarmRingtones(context: Context): List<Pair<String, String>> {
            val out = mutableListOf<Pair<String, String>>()
            val manager = RingtoneManager(context).apply {
                setType(RingtoneManager.TYPE_ALARM)
            }
            val total = runCatching { manager.cursor.count }.getOrDefault(0)
            for (i in 0 until total) {
                val uri = manager.getRingtoneUri(i) ?: continue
                val title = manager.getRingtone(i)?.getTitle(context) ?: continue
                out.add(title to uri.toString())
            }
            return out
        }

        fun alarmStreamVolume(context: Context): Int {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            return audio.getStreamVolume(AudioManager.STREAM_ALARM)
        }
    }
}

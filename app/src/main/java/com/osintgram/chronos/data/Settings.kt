package com.osintgram.chronos.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf

/**
 * One persisted, observable setting. Reading [value] inside a composable
 * subscribes it, so a change takes effect on screen immediately.
 */
class Setting<T>(val key: String, val default: T) {

    private val state = mutableStateOf(default)

    val value: T get() = state.value

    fun set(v: T) {
        state.value = v
        Settings.write(key, v)
    }

    fun load(v: T) {
        state.value = v
    }

    fun resetToDefault() = set(default)
}

/**
 * Every user-facing option in the app. All of them persist and all of them are
 * read by the screens that they control — there are no dead toggles here.
 */
object Settings {

    private const val PREFS = "chronos_settings"
    private var prefs: SharedPreferences? = null

    // ---- Appearance -------------------------------------------------------
    val themeMode = Setting("theme_mode", "system")        // system | light | dark
    val accent = Setting("accent", "blue")                 // blue | violet | teal | amber | rose | green
    /** Named look: midnight | obsidian | aurora | ocean | forest | sunset | lavender | minimal | custom. */
    val themePreset = Setting("theme_preset", "midnight")
    /** When on, transitions keep their shape but take no time. */
    val reduceMotion = Setting("reduce_motion", false)
    val use24Hour = Setting("use_24_hour", false)
    val amoledBlack = Setting("amoled_black", true)
    val showSeconds = Setting("show_seconds", true)

    // ---- Logo / live clock ------------------------------------------------
    val logoStyle = Setting("logo_style", "analog")          // analog | digital
    val clockSecondHand = Setting("clock_second_hand", true)
    val clockSmooth = Setting("clock_smooth", true)
    val textScale = Setting("text_scale", 1.0f)

    // ---- Alarms -----------------------------------------------------------
    val defaultSnooze = Setting("default_snooze", 5)
    val defaultVibrate = Setting("default_vibrate", true)
    val defaultVolumeRamp = Setting("default_volume_ramp", true)
    val defaultSkipHolidays = Setting("default_skip_holidays", false)
    val defaultDeleteAfterRing = Setting("default_delete_after_ring", false)
    val holidaySkipping = Setting("holiday_skipping", true)
    val alarmVolume = Setting("alarm_volume", 0.8f)
    val snoozeLimit = Setting("snooze_limit", 3)
    val showCountdown = Setting("show_countdown", true)
    val fullScreenAlarm = Setting("full_screen_alarm", true)

    // ---- Timer ------------------------------------------------------------
    val timerRunningSound = Setting("timer_running_sound", true)
    val timerDoneSound = Setting("timer_done_sound", true)
    val timerVibrate = Setting("timer_vibrate", true)
    val keepScreenOnTimer = Setting("keep_screen_on_timer", true)
    val timerStepMinutes = Setting("timer_step_minutes", 1)
    val timerBubble = Setting("timer_bubble", false)

    // ---- Stopwatch --------------------------------------------------------
    val stopwatchSound = Setting("stopwatch_sound", true)
    val haptics = Setting("haptics", true)

    // ---- Bedtime mode -----------------------------------------------------
    val bedtimeEnabled = Setting("bedtime_enabled", false)
    val bedtimeStart = Setting("bedtime_start", 22 * 60 + 30)   // minutes from midnight
    val bedtimeEnd = Setting("bedtime_end", 6 * 60 + 30)
    val bedtimeDnd = Setting("bedtime_dnd", false)
    val bedtimeNotify = Setting("bedtime_notify", true)

    // ---- Wellness ---------------------------------------------------------
    val stepGoal = Setting("wellness_step_goal", 8000)
    val waterGoalMl = Setting("wellness_water_goal_ml", 2500)
    val sleepGoalMinutes = Setting("wellness_sleep_goal_minutes", 450)
    val meditationMinutes = Setting("wellness_meditation_minutes", 10)
    val wellnessBell = Setting("wellness_bell", true)
    val wellnessBellTone = Setting("wellness_bell_tone", "classic_bell")
    /**
     * Health Connect integration.
     *
     * Off in this build: the app tracks on the phone instead. The code is kept
     * and every entry point checks this flag, so the card, the sync and the
     * permission requests all disappear together.
     */
    val healthConnectEnabled = Setting("health_connect_enabled", false)
    val healthConnectSync = Setting("wellness_health_connect", false)

    // ---- Screen time ------------------------------------------------------
    /**
     * The app-time limit feature as a whole: the Limits tab, the watcher, the
     * blocker and the accessibility guard.
     *
     * Off by default. The code is kept and every entry point checks this flag,
     * so the feature can come back without being rebuilt — and so nothing of it
     * can run while it is off.
     */
    // ---- Feature switches ------------------------------------------------
    // Off by default: a fresh install is a clock (alarms and the timer), and the
    // rest of the app is turned on from Settings → Features.
    val featureWorldClock = Setting("feature_world_clock", false)
    val featureStopwatch = Setting("feature_stopwatch", false)
    val featureTasks = Setting("feature_tasks", false)
    val featureWellness = Setting("feature_wellness", false)
    val featureScreenTime = Setting("feature_screen_time", false)
    val featureInterval = Setting("feature_interval", false)
    val featureBedtime = Setting("feature_bedtime", false)
    val limitsEnabled = Setting("limits_enabled", false)
    /**
     * The Quick add row on Wellness → Today.
     *
     * Off: the row is not drawn, and the water tile no longer pretends to scroll
     * to it. Water, steps and sleep can still be logged from their own sections.
     */
    val quickAddEnabled = Setting("quick_add_enabled", false)
    /**
     * The Appearance section of Settings: theme, look, accent, 24-hour time,
     * AMOLED, reduce motion and world-clock seconds.
     *
     * Off: the section and its index chip are not drawn, and the app keeps
     * whatever was chosen before. The values still work — only the screen to
     * change them is hidden.
     */
    val appearanceEnabled = Setting("appearance_enabled", false)
    val screenTimeLimiter = Setting("screen_time_limiter", false)
    /**
     * The hour the limits reset. A midnight reset hands a fresh allowance to
     * someone still up at 1 am, so the day starts when the user says it does.
     */
    val dayStartHour = Setting("day_start_hour", 7)
    /**
     * When on, a limited app is sent home the moment its time is used up.
     * When off, the limit guard does nothing at all — the switch is honest
     * rather than decorative.
     */
    val strictLimits = Setting("strict_limits", true)

    // ---- General / diagnostics -------------------------------------------
    val keepScreenOn = Setting("keep_screen_on", false)
    val confirmDelete = Setting("confirm_delete", true)
    val diagnosticsEnabled = Setting("diagnostics_enabled", true)
    val logcatCapture = Setting("logcat_capture", true)
    /** Keeps a foreground service alive so steps and sync keep running when closed. */
    val keepAlive = Setting("keep_alive", false)
    val updateWifiOnly = Setting("update_wifi_only", true)

    // ---- Widget style -----------------------------------------------------
    val widgetBgStyle = Setting("widget_bg_style", "half")     // half | transparent | white | blue | custom
    val widgetBgColor = Setting("widget_bg_color", 0xCC171B23.toInt())
    val widgetTextColor = Setting("widget_text_color", 0xFFEDEFF3.toInt())
    val widgetTextSize = Setting("widget_text_size", 24)
    val widgetClockFormat = Setting("widget_clock_format", "12s")   // 12s | 12 | 24s | 24

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val p = prefs ?: return

        themeMode.load(p.getString(themeMode.key, themeMode.default) ?: "system")
        accent.load(p.getString(accent.key, accent.default) ?: "blue")
        themePreset.load(p.getString(themePreset.key, themePreset.default) ?: "midnight")
        reduceMotion.load(p.getBoolean(reduceMotion.key, reduceMotion.default))
        use24Hour.load(p.getBoolean(use24Hour.key, use24Hour.default))
        amoledBlack.load(p.getBoolean(amoledBlack.key, amoledBlack.default))
        showSeconds.load(p.getBoolean(showSeconds.key, showSeconds.default))
        logoStyle.load(p.getString(logoStyle.key, logoStyle.default) ?: "analog")
        clockSecondHand.load(p.getBoolean(clockSecondHand.key, clockSecondHand.default))
        clockSmooth.load(p.getBoolean(clockSmooth.key, clockSmooth.default))
        textScale.load(p.getFloat(textScale.key, textScale.default))

        defaultSnooze.load(p.getInt(defaultSnooze.key, defaultSnooze.default))
        defaultVibrate.load(p.getBoolean(defaultVibrate.key, defaultVibrate.default))
        defaultVolumeRamp.load(p.getBoolean(defaultVolumeRamp.key, defaultVolumeRamp.default))
        defaultSkipHolidays.load(p.getBoolean(defaultSkipHolidays.key, defaultSkipHolidays.default))
        defaultDeleteAfterRing.load(
            p.getBoolean(defaultDeleteAfterRing.key, defaultDeleteAfterRing.default)
        )
        holidaySkipping.load(p.getBoolean(holidaySkipping.key, holidaySkipping.default))
        alarmVolume.load(p.getFloat(alarmVolume.key, alarmVolume.default))
        snoozeLimit.load(p.getInt(snoozeLimit.key, snoozeLimit.default))
        showCountdown.load(p.getBoolean(showCountdown.key, showCountdown.default))
        fullScreenAlarm.load(p.getBoolean(fullScreenAlarm.key, fullScreenAlarm.default))

        timerRunningSound.load(p.getBoolean(timerRunningSound.key, timerRunningSound.default))
        timerDoneSound.load(p.getBoolean(timerDoneSound.key, timerDoneSound.default))
        timerVibrate.load(p.getBoolean(timerVibrate.key, timerVibrate.default))
        keepScreenOnTimer.load(p.getBoolean(keepScreenOnTimer.key, keepScreenOnTimer.default))
        timerStepMinutes.load(p.getInt(timerStepMinutes.key, timerStepMinutes.default))
        timerBubble.load(p.getBoolean(timerBubble.key, timerBubble.default))

        stopwatchSound.load(p.getBoolean(stopwatchSound.key, stopwatchSound.default))
        haptics.load(p.getBoolean(haptics.key, haptics.default))
        bedtimeEnabled.load(p.getBoolean(bedtimeEnabled.key, bedtimeEnabled.default))
        bedtimeStart.load(p.getInt(bedtimeStart.key, bedtimeStart.default))
        bedtimeEnd.load(p.getInt(bedtimeEnd.key, bedtimeEnd.default))
        bedtimeDnd.load(p.getBoolean(bedtimeDnd.key, bedtimeDnd.default))
        bedtimeNotify.load(p.getBoolean(bedtimeNotify.key, bedtimeNotify.default))

        stepGoal.load(p.getInt(stepGoal.key, stepGoal.default))
        waterGoalMl.load(p.getInt(waterGoalMl.key, waterGoalMl.default))
        sleepGoalMinutes.load(p.getInt(sleepGoalMinutes.key, sleepGoalMinutes.default))
        meditationMinutes.load(p.getInt(meditationMinutes.key, meditationMinutes.default))
        wellnessBell.load(p.getBoolean(wellnessBell.key, wellnessBell.default))
        wellnessBellTone.load(p.getString(wellnessBellTone.key, wellnessBellTone.default) ?: "classic_bell")
        healthConnectEnabled.load(p.getBoolean(healthConnectEnabled.key, healthConnectEnabled.default))
        healthConnectSync.load(p.getBoolean(healthConnectSync.key, healthConnectSync.default))
        featureWorldClock.load(p.getBoolean(featureWorldClock.key, featureWorldClock.default))
        featureStopwatch.load(p.getBoolean(featureStopwatch.key, featureStopwatch.default))
        featureTasks.load(p.getBoolean(featureTasks.key, featureTasks.default))
        featureWellness.load(p.getBoolean(featureWellness.key, featureWellness.default))
        featureScreenTime.load(p.getBoolean(featureScreenTime.key, featureScreenTime.default))
        featureInterval.load(p.getBoolean(featureInterval.key, featureInterval.default))
        featureBedtime.load(p.getBoolean(featureBedtime.key, featureBedtime.default))
        limitsEnabled.load(p.getBoolean(limitsEnabled.key, limitsEnabled.default))
        quickAddEnabled.load(p.getBoolean(quickAddEnabled.key, quickAddEnabled.default))
        appearanceEnabled.load(p.getBoolean(appearanceEnabled.key, appearanceEnabled.default))
        screenTimeLimiter.load(p.getBoolean(screenTimeLimiter.key, screenTimeLimiter.default))
        dayStartHour.load(p.getInt(dayStartHour.key, dayStartHour.default))
        strictLimits.load(p.getBoolean(strictLimits.key, strictLimits.default))

        keepScreenOn.load(p.getBoolean(keepScreenOn.key, keepScreenOn.default))
        confirmDelete.load(p.getBoolean(confirmDelete.key, confirmDelete.default))
        diagnosticsEnabled.load(p.getBoolean(diagnosticsEnabled.key, diagnosticsEnabled.default))
        logcatCapture.load(p.getBoolean(logcatCapture.key, logcatCapture.default))
        keepAlive.load(p.getBoolean(keepAlive.key, keepAlive.default))
        updateWifiOnly.load(p.getBoolean(updateWifiOnly.key, updateWifiOnly.default))
        widgetBgStyle.load(p.getString(widgetBgStyle.key, widgetBgStyle.default) ?: "half")
        widgetBgColor.load(p.getInt(widgetBgColor.key, widgetBgColor.default))
        widgetTextColor.load(p.getInt(widgetTextColor.key, widgetTextColor.default))
        widgetTextSize.load(p.getInt(widgetTextSize.key, widgetTextSize.default))
        widgetClockFormat.load(
            p.getString(widgetClockFormat.key, widgetClockFormat.default) ?: "12s",
        )
    }

    internal fun write(key: String, value: Any?) {
        val editor = prefs?.edit() ?: return
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
            is String -> editor.putString(key, value)
            else -> return
        }
        editor.apply()
    }

    /** Puts every option back to its factory value. */
    fun resetAll() {
        themeMode.resetToDefault()
        accent.resetToDefault()
        themePreset.resetToDefault()
        reduceMotion.resetToDefault()
        use24Hour.resetToDefault()
        amoledBlack.resetToDefault()
        showSeconds.resetToDefault()
        logoStyle.resetToDefault()
        clockSecondHand.resetToDefault()
        clockSmooth.resetToDefault()
        textScale.resetToDefault()
        defaultSnooze.resetToDefault()
        defaultVibrate.resetToDefault()
        defaultVolumeRamp.resetToDefault()
        defaultSkipHolidays.resetToDefault()
        defaultDeleteAfterRing.resetToDefault()
        holidaySkipping.resetToDefault()
        alarmVolume.resetToDefault()
        snoozeLimit.resetToDefault()
        showCountdown.resetToDefault()
        fullScreenAlarm.resetToDefault()
        timerRunningSound.resetToDefault()
        timerDoneSound.resetToDefault()
        timerVibrate.resetToDefault()
        keepScreenOnTimer.resetToDefault()
        timerStepMinutes.resetToDefault()
        timerBubble.resetToDefault()
        stopwatchSound.resetToDefault()
        haptics.resetToDefault()
        bedtimeEnabled.resetToDefault()
        bedtimeStart.resetToDefault()
        bedtimeEnd.resetToDefault()
        bedtimeDnd.resetToDefault()
        bedtimeNotify.resetToDefault()
        stepGoal.resetToDefault()
        waterGoalMl.resetToDefault()
        sleepGoalMinutes.resetToDefault()
        meditationMinutes.resetToDefault()
        wellnessBell.resetToDefault()
        wellnessBellTone.resetToDefault()
        healthConnectEnabled.resetToDefault()
        healthConnectSync.resetToDefault()
        featureWorldClock.resetToDefault()
        featureStopwatch.resetToDefault()
        featureTasks.resetToDefault()
        featureWellness.resetToDefault()
        featureScreenTime.resetToDefault()
        featureInterval.resetToDefault()
        featureBedtime.resetToDefault()
        limitsEnabled.resetToDefault()
        quickAddEnabled.resetToDefault()
        appearanceEnabled.resetToDefault()
        screenTimeLimiter.resetToDefault()
        dayStartHour.resetToDefault()
        strictLimits.resetToDefault()
        keepScreenOn.resetToDefault()
        confirmDelete.resetToDefault()
        diagnosticsEnabled.resetToDefault()
        logcatCapture.resetToDefault()
        keepAlive.resetToDefault()
        updateWifiOnly.resetToDefault()
        widgetBgStyle.resetToDefault()
        widgetBgColor.resetToDefault()
        widgetTextColor.resetToDefault()
        widgetTextSize.resetToDefault()
        widgetClockFormat.resetToDefault()
    }

    /** Every option as key/value pairs, for the settings backup file. */
    fun snapshot(): Map<String, Any> = mapOf(
        themeMode.key to themeMode.value,
        accent.key to accent.value,
        themePreset.key to themePreset.value,
        reduceMotion.key to reduceMotion.value,
        use24Hour.key to use24Hour.value,
        amoledBlack.key to amoledBlack.value,
        showSeconds.key to showSeconds.value,
        logoStyle.key to logoStyle.value,
        clockSecondHand.key to clockSecondHand.value,
        clockSmooth.key to clockSmooth.value,
        textScale.key to textScale.value,
        defaultSnooze.key to defaultSnooze.value,
        defaultVibrate.key to defaultVibrate.value,
        defaultVolumeRamp.key to defaultVolumeRamp.value,
        defaultSkipHolidays.key to defaultSkipHolidays.value,
        defaultDeleteAfterRing.key to defaultDeleteAfterRing.value,
        holidaySkipping.key to holidaySkipping.value,
        alarmVolume.key to alarmVolume.value,
        snoozeLimit.key to snoozeLimit.value,
        showCountdown.key to showCountdown.value,
        fullScreenAlarm.key to fullScreenAlarm.value,
        timerRunningSound.key to timerRunningSound.value,
        timerDoneSound.key to timerDoneSound.value,
        timerVibrate.key to timerVibrate.value,
        keepScreenOnTimer.key to keepScreenOnTimer.value,
        timerStepMinutes.key to timerStepMinutes.value,
        timerBubble.key to timerBubble.value,
        stopwatchSound.key to stopwatchSound.value,
        haptics.key to haptics.value,
        bedtimeEnabled.key to bedtimeEnabled.value,
        bedtimeStart.key to bedtimeStart.value,
        bedtimeEnd.key to bedtimeEnd.value,
        bedtimeDnd.key to bedtimeDnd.value,
        bedtimeNotify.key to bedtimeNotify.value,
        stepGoal.key to stepGoal.value,
        waterGoalMl.key to waterGoalMl.value,
        sleepGoalMinutes.key to sleepGoalMinutes.value,
        meditationMinutes.key to meditationMinutes.value,
        wellnessBell.key to wellnessBell.value,
        wellnessBellTone.key to wellnessBellTone.value,
        healthConnectEnabled.key to healthConnectEnabled.value,
        healthConnectSync.key to healthConnectSync.value,
        featureWorldClock.key to featureWorldClock.value,
        featureStopwatch.key to featureStopwatch.value,
        featureTasks.key to featureTasks.value,
        featureWellness.key to featureWellness.value,
        featureScreenTime.key to featureScreenTime.value,
        featureInterval.key to featureInterval.value,
        featureBedtime.key to featureBedtime.value,
        limitsEnabled.key to limitsEnabled.value,
        quickAddEnabled.key to quickAddEnabled.value,
        appearanceEnabled.key to appearanceEnabled.value,
        screenTimeLimiter.key to screenTimeLimiter.value,
        dayStartHour.key to dayStartHour.value,
        strictLimits.key to strictLimits.value,
        keepScreenOn.key to keepScreenOn.value,
        confirmDelete.key to confirmDelete.value,
        diagnosticsEnabled.key to diagnosticsEnabled.value,
        logcatCapture.key to logcatCapture.value,
        keepAlive.key to keepAlive.value,
        updateWifiOnly.key to updateWifiOnly.value,
        widgetBgStyle.key to widgetBgStyle.value,
        widgetBgColor.key to widgetBgColor.value,
        widgetTextColor.key to widgetTextColor.value,
        widgetTextSize.key to widgetTextSize.value,
        widgetClockFormat.key to widgetClockFormat.value,
    )

    /** Applies a settings backup. Unknown or wrong-typed keys are ignored. */
    fun restore(values: Map<String, Any>) {
        values.forEach { (key, raw) ->
            val text = raw.toString()
            val asBool = text.toBooleanStrictOrNull()
            val asInt = text.toIntOrNull()
            when (key) {
                themeMode.key -> themeMode.set(text)
                accent.key -> accent.set(text)
                use24Hour.key -> asBool?.let { use24Hour.set(it) }
                amoledBlack.key -> asBool?.let { amoledBlack.set(it) }
                showSeconds.key -> asBool?.let { showSeconds.set(it) }
                logoStyle.key -> logoStyle.set(text)
                clockSecondHand.key -> asBool?.let { clockSecondHand.set(it) }
                clockSmooth.key -> asBool?.let { clockSmooth.set(it) }
                textScale.key -> text.toFloatOrNull()?.let { textScale.set(it) }
                defaultSnooze.key -> text.toIntOrNull()?.let { defaultSnooze.set(it) }
                defaultVibrate.key -> asBool?.let { defaultVibrate.set(it) }
                defaultVolumeRamp.key -> asBool?.let { defaultVolumeRamp.set(it) }
                defaultSkipHolidays.key -> asBool?.let { defaultSkipHolidays.set(it) }
                defaultDeleteAfterRing.key -> asBool?.let { defaultDeleteAfterRing.set(it) }
                holidaySkipping.key -> asBool?.let { holidaySkipping.set(it) }
                alarmVolume.key -> text.toFloatOrNull()?.let { alarmVolume.set(it) }
                snoozeLimit.key -> text.toIntOrNull()?.let { snoozeLimit.set(it) }
                showCountdown.key -> asBool?.let { showCountdown.set(it) }
                fullScreenAlarm.key -> asBool?.let { fullScreenAlarm.set(it) }
                timerRunningSound.key -> asBool?.let { timerRunningSound.set(it) }
                timerDoneSound.key -> asBool?.let { timerDoneSound.set(it) }
                timerVibrate.key -> asBool?.let { timerVibrate.set(it) }
                keepScreenOnTimer.key -> asBool?.let { keepScreenOnTimer.set(it) }
                timerStepMinutes.key -> text.toIntOrNull()?.let { timerStepMinutes.set(it) }
                timerBubble.key -> asBool?.let { timerBubble.set(it) }
                stopwatchSound.key -> asBool?.let { stopwatchSound.set(it) }
                haptics.key -> asBool?.let { haptics.set(it) }
                bedtimeEnabled.key -> asBool?.let { bedtimeEnabled.set(it) }
                bedtimeStart.key -> text.toIntOrNull()?.let { bedtimeStart.set(it) }
                bedtimeEnd.key -> text.toIntOrNull()?.let { bedtimeEnd.set(it) }
                bedtimeDnd.key -> asBool?.let { bedtimeDnd.set(it) }
                bedtimeNotify.key -> asBool?.let { bedtimeNotify.set(it) }
                stepGoal.key -> text.toIntOrNull()?.let { stepGoal.set(it.coerceIn(500, 50_000)) }
                waterGoalMl.key -> text.toIntOrNull()?.let { waterGoalMl.set(it.coerceIn(250, 10_000)) }
                sleepGoalMinutes.key -> text.toIntOrNull()?.let { sleepGoalMinutes.set(it.coerceIn(240, 900)) }
                meditationMinutes.key -> text.toIntOrNull()?.let { meditationMinutes.set(it.coerceIn(1, 120)) }
                wellnessBell.key -> asBool?.let { wellnessBell.set(it) }
                wellnessBellTone.key -> wellnessBellTone.set(text)
                healthConnectEnabled.key -> asBool?.let { healthConnectEnabled.set(it) }
                healthConnectSync.key -> asBool?.let { healthConnectSync.set(it) }
                featureWorldClock.key -> asBool?.let { featureWorldClock.set(it) }
                featureStopwatch.key -> asBool?.let { featureStopwatch.set(it) }
                featureTasks.key -> asBool?.let { featureTasks.set(it) }
                featureWellness.key -> asBool?.let { featureWellness.set(it) }
                featureScreenTime.key -> asBool?.let { featureScreenTime.set(it) }
                featureInterval.key -> asBool?.let { featureInterval.set(it) }
                featureBedtime.key -> asBool?.let { featureBedtime.set(it) }
                limitsEnabled.key -> asBool?.let { limitsEnabled.set(it) }
                quickAddEnabled.key -> asBool?.let { quickAddEnabled.set(it) }
                appearanceEnabled.key -> asBool?.let { appearanceEnabled.set(it) }
                screenTimeLimiter.key -> asBool?.let { screenTimeLimiter.set(it) }
                dayStartHour.key -> asInt?.let { dayStartHour.set(it.coerceIn(0, 23)) }
                strictLimits.key -> asBool?.let { strictLimits.set(it) }
                keepScreenOn.key -> asBool?.let { keepScreenOn.set(it) }
                confirmDelete.key -> asBool?.let { confirmDelete.set(it) }
                diagnosticsEnabled.key -> asBool?.let { diagnosticsEnabled.set(it) }
                logcatCapture.key -> asBool?.let { logcatCapture.set(it) }
                keepAlive.key -> asBool?.let { keepAlive.set(it) }
                updateWifiOnly.key -> asBool?.let { updateWifiOnly.set(it) }
                widgetBgStyle.key -> widgetBgStyle.set(text)
                widgetBgColor.key -> text.toIntOrNull()?.let { widgetBgColor.set(it) }
                widgetTextColor.key -> text.toIntOrNull()?.let { widgetTextColor.set(it) }
                widgetTextSize.key -> text.toIntOrNull()?.let { widgetTextSize.set(it) }
                widgetClockFormat.key -> widgetClockFormat.set(text)
            }
        }
    }
}

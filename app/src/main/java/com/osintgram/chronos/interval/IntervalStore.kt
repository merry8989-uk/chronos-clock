package com.osintgram.chronos.interval

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.osintgram.chronos.diagnostics.DiagnosticsLogger
import org.json.JSONObject

/**
 * The one interval reminder the app holds.
 *
 * Stored as JSON in SharedPreferences so the boot receiver can re-arm it
 * without needing an Activity, and so a damaged record falls back to the
 * default rather than crashing at launch.
 */
object IntervalStore {

    private const val PREFS = "chronos_interval"
    private const val KEY = "config"

    private var prefs: android.content.SharedPreferences? = null

    /** The current config; Compose reads this directly. */
    var config: IntervalConfig by mutableStateOf(IntervalConfig())
        private set

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        config = read()
    }

    fun load(context: Context): IntervalConfig {
        if (prefs == null) init(context)
        return config
    }

    fun save(context: Context, next: IntervalConfig) {
        if (prefs == null) init(context)
        config = next
        val json = JSONObject()
            .put("label", next.label)
            .put("intervalMinutes", next.intervalMinutes)
            .put("startHour", next.startHour)
            .put("startMinute", next.startMinute)
            .put("endHour", next.endHour)
            .put("endMinute", next.endMinute)
            .put("enabled", next.enabled)
        prefs?.edit()?.putString(KEY, json.toString())?.apply()
    }

    private fun read(): IntervalConfig {
        val raw = runCatching { prefs?.getString(KEY, null) }.getOrNull() ?: return IntervalConfig()
        return runCatching {
            val o = JSONObject(raw)
            IntervalConfig(
                label = o.optString("label", "Break · water · stretch"),
                intervalMinutes = o.optInt("intervalMinutes", 45).coerceIn(1, 720),
                startHour = o.optInt("startHour", 9).coerceIn(0, 23),
                startMinute = o.optInt("startMinute", 0).coerceIn(0, 59),
                endHour = o.optInt("endHour", 21).coerceIn(0, 23),
                endMinute = o.optInt("endMinute", 0).coerceIn(0, 59),
                enabled = o.optBoolean("enabled", false),
            )
        }.getOrElse {
            DiagnosticsLogger.log("Interval", "Stored interval config was damaged: ${it.message}")
            IntervalConfig()
        }
    }
}

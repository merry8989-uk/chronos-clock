package com.osintgram.chronos.interval

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * A reminder that repeats every so many minutes inside a daily window.
 *
 * "Every 45 minutes between 9 in the morning and 9 at night" is one of these.
 * The window is what makes it useful rather than annoying: a reminder that
 * keeps firing at 3 am is a bug, not a feature.
 */
data class IntervalConfig(
    val label: String = "Break · water · stretch",
    val intervalMinutes: Int = 45,
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val endHour: Int = 21,
    val endMinute: Int = 0,
    val enabled: Boolean = false,
) {
    /** Minutes since midnight when the window opens and closes. */
    val startMinuteOfDay: Int get() = startHour * 60 + startMinute
    val endMinuteOfDay: Int get() = endHour * 60 + endMinute

    /** A window that closes before it opens runs past midnight. */
    val crossesMidnight: Boolean get() = endMinuteOfDay <= startMinuteOfDay

    val isValid: Boolean
        get() = intervalMinutes in 1..720 &&
            startHour in 0..23 && endHour in 0..23 &&
            startMinute in 0..59 && endMinute in 0..59
}

/**
 * When the next reminder should fire.
 *
 * Kept separate from the scheduler so the rule can be tested without Android:
 * the scheduler only has one job, handing this instant to AlarmManager.
 */
object IntervalLogic {

    /**
     * The next instant after [nowMillis] that a reminder should fire, or null
     * when the reminder is off or the config is not usable.
     *
     * Inside the window the next one is simply one interval later; when that
     * would land past the end of the window, the reminder waits for the window
     * to open tomorrow rather than firing outside the hours the user chose.
     */
    fun nextTrigger(
        nowMillis: Long,
        config: IntervalConfig,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long? {
        if (!config.enabled || !config.isValid) return null
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val startToday = startOf(today, config, zone)
        val endToday = endOf(today, config, zone)

        if (nowMillis < startToday) return startToday
        if (nowMillis < endToday) {
            val next = nowMillis + config.intervalMinutes * 60_000L
            return if (next <= endToday) next else startOf(today.plusDays(1), config, zone)
        }
        return startOf(today.plusDays(1), config, zone)
    }

    private fun startOf(date: LocalDate, config: IntervalConfig, zone: ZoneId): Long =
        date.atTime(config.startHour, config.startMinute).atZone(zone).toInstant().toEpochMilli()

    private fun endOf(date: LocalDate, config: IntervalConfig, zone: ZoneId): Long {
        val endDate = if (config.crossesMidnight) date.plusDays(1) else date
        return endDate.atTime(config.endHour, config.endMinute).atZone(zone).toInstant().toEpochMilli()
    }

    /** "9:00 am – 9:00 pm" for the summary line. */
    fun windowLabel(config: IntervalConfig): String =
        "${clock(config.startHour, config.startMinute)} – ${clock(config.endHour, config.endMinute)}"

    /** "10:30 am" — the app's own 12-hour reading, lower case meridiem. */
    fun clock(hour: Int, minute: Int): String {
        val h = ((hour % 24) + 24) % 24
        val m = ((minute % 60) + 60) % 60
        val twelve = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        val meridiem = if (h < 12) "am" else "pm"
        return String.format(java.util.Locale.US, "%d:%02d %s", twelve, m, meridiem)
    }
}

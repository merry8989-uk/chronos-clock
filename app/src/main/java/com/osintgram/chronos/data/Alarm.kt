package com.osintgram.chronos.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * One alarm. [repeatDays] uses ISO day numbers (1 = Monday ... 7 = Sunday);
 * an empty set means the alarm fires once and then switches itself off.
 */
data class Alarm(
    val id: Long = 0L,
    val hour: Int = 7,
    val minute: Int = 0,
    val label: String = "",
    val enabled: Boolean = true,
    val repeatDays: Set<Int> = emptySet(),
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 5,
    val skipHolidays: Boolean = false,
    val deleteAfterRing: Boolean = false,
    val soundUri: String? = null,
    val volumeRamp: Boolean = true,
    val missions: List<MissionSpec> = emptyList(),
    val wallpaperPaths: List<String> = emptyList(),
    val randomWallpaper: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
) {

    /** "Every day", "Mon to Fri", "Weekends", "Mon, Wed, Fri" or "Once". */
    /** True when dismissing this alarm requires completing missions. */
    val hasMissions: Boolean get() = missions.isNotEmpty()

    fun missionSummary(): String =
        if (missions.isEmpty()) "None"
        else missions.joinToString(" → ") { spec ->
            val info = MissionSpec.info(spec.type)
            val title = info?.title ?: spec.type
            val unit = info?.unit ?: ""
            if (spec.count <= 1) title else "$title ${spec.count}"
        }

    fun repeatSummary(): String {
        if (repeatDays.isEmpty()) return "Once"
        if (repeatDays.size == 7) return "Every day"
        if (repeatDays == setOf(1, 2, 3, 4, 5)) return "Mon to Fri"
        if (repeatDays == setOf(6, 7)) return "Weekends"
        return repeatDays.sorted().joinToString(", ") { dayShort(it) }
    }

    fun timeText(use24Hour: Boolean): String = java.time.LocalTime.of(
        hour.coerceIn(0, 23),
        minute.coerceIn(0, 59),
    ).format(
        java.time.format.DateTimeFormatter.ofPattern(if (use24Hour) "HH:mm" else "hh:mm"),
    )

    fun meridiem(use24Hour: Boolean): String = when {
        use24Hour -> ""
        // Same clamp as timeText: a stored hour of 25 shows 23:59, so it must
        // read pm, not pm-because-25-is-past-noon.
        hour.coerceIn(0, 23) < 12 -> "am"
        else -> "pm"
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("hour", hour)
        .put("minute", minute)
        .put("label", label)
        .put("enabled", enabled)
        .put("repeatDays", JSONArray(repeatDays.sorted()))
        .put("vibrate", vibrate)
        .put("snoozeMinutes", snoozeMinutes)
        .put("skipHolidays", skipHolidays)
        .put("deleteAfterRing", deleteAfterRing)
        .put("soundUri", soundUri ?: JSONObject.NULL)
        .put("volumeRamp", volumeRamp)
        .put("missions", MissionSpec.listToJson(missions))
        .put("wallpaperPaths", JSONArray(wallpaperPaths))
        .put("randomWallpaper", randomWallpaper)
        .put("createdAt", createdAt)

    companion object {

        fun dayShort(iso: Int): String = runCatching {
            DayOfWeek.of(iso.coerceIn(1, 7))
                .getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH)
        }.getOrDefault("")

        fun fromJson(o: JSONObject): Alarm {
            val days = mutableSetOf<Int>()
            o.optJSONArray("repeatDays")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val day = arr.optInt(i)
                    // 1..7 only: a stored 0 or 9 would never match a weekday and
                    // would quietly make the alarm never fire.
                    if (day in 1..7) days.add(day)
                }
            }
            return Alarm(
                id = o.optLong("id"),
                hour = o.optInt("hour", 7),
                minute = o.optInt("minute", 0),
                label = o.optString("label", ""),
                enabled = o.optBoolean("enabled", true),
                repeatDays = days,
                vibrate = o.optBoolean("vibrate", true),
                snoozeMinutes = o.optInt("snoozeMinutes", 5),
                skipHolidays = o.optBoolean("skipHolidays", false),
                deleteAfterRing = o.optBoolean("deleteAfterRing", false),
                soundUri = if (o.isNull("soundUri")) null else o.optString("soundUri").takeIf { it.isNotEmpty() },
                volumeRamp = o.optBoolean("volumeRamp", true),
                missions = MissionSpec.listFromJson(o.optJSONArray("missions")),
                wallpaperPaths = o.optJSONArray("wallpaperPaths")?.let { arr ->
                    (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { p -> p.isNotEmpty() } }
                } ?: emptyList(),
                randomWallpaper = o.optBoolean("randomWallpaper", false),
                createdAt = o.optLong("createdAt"),
            )
        }

        /**
         * The next moment this alarm should ring, as epoch millis, or null when
         * it can never fire. Holidays are skipped when the alarm asks for it.
         */
        fun nextTriggerMillis(
            alarm: Alarm,
            now: ZonedDateTime = ZonedDateTime.now(),
            holidays: Set<LocalDate> = emptySet(),
        ): Long? {
            // A disabled alarm has no next trigger: the caller cannot forget to
            // check, and the scheduler no longer arms alarms that are switched off.
            if (!alarm.enabled) return null
            val zone: ZoneId = now.zone
            for (offset in 0..400) {
                val date = now.toLocalDate().plusDays(offset.toLong())
                if (alarm.repeatDays.isNotEmpty()) {
                    val dow: DayOfWeek = date.dayOfWeek
                    if (dow.value !in alarm.repeatDays) continue
                }
                if (alarm.skipHolidays && date in holidays) continue
                val candidate: LocalDateTime = date.atTime(
                    alarm.hour.coerceIn(0, 23),
                    alarm.minute.coerceIn(0, 59),
                )
                val zoned = candidate.atZone(zone)
                if (zoned.isAfter(now)) return zoned.toInstant().toEpochMilli()
            }
            return null
        }
    }
}

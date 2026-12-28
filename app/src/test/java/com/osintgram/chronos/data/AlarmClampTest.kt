package com.osintgram.chronos.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

/** A damaged or switched-off alarm must never throw or ring at the wrong time. */
class AlarmClampTest {

    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2026, 12, 28, 6, 0, 0, 0, zone)

    @Test
    fun `a disabled alarm has no next trigger`() {
        val alarm = Alarm(id = 1, hour = 7, minute = 0, enabled = false)
        assertNull(Alarm.nextTriggerMillis(alarm, now))
    }

    @Test
    fun `an out of range hour or minute is clamped rather than throwing`() {
        val alarm = Alarm(id = 1, hour = 25, minute = 75, enabled = true)
        val trigger = Alarm.nextTriggerMillis(alarm, now)
        assertEquals(
            ZonedDateTime.of(2026, 12, 28, 23, 59, 0, 0, zone).toInstant().toEpochMilli(),
            trigger,
        )
    }

    @Test
    fun `the meridiem follows the clamped hour`() {
        val alarm = Alarm(id = 1, hour = 25, minute = 75)
        assertEquals("23:59", alarm.timeText(use24Hour = true))
        assertEquals("", alarm.meridiem(use24Hour = true))
        assertEquals("pm", alarm.meridiem(use24Hour = false))
    }

    @Test
    fun `only real weekdays survive a load`() {
        val json = org.json.JSONObject()
            .put("id", 1L)
            .put("hour", 7)
            .put("minute", 0)
            .put("repeatDays", org.json.JSONArray(listOf(0, 1, 9, 7)))
        val alarm = Alarm.fromJson(json)
        assertEquals(setOf(1, 7), alarm.repeatDays)
    }
}

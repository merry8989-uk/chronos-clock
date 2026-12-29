package com.osintgram.chronos.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * "Does the alarm ring at the time that was set?" — the timing path itself.
 *
 * The rule: the trigger is the next instant whose local clock reads exactly the
 * alarm's hour and minute, strictly after now. These tests pin that across the
 * cases where a naive implementation goes wrong: month and year rollovers, a
 * daylight-saving gap, a daylight-saving overlap, and a sweep of "now" values
 * through a whole day.
 */
class AlarmTimingTest {

    private val kolkata: ZoneId = ZoneId.of("Asia/Kolkata")

    private fun trigger(alarm: Alarm, now: ZonedDateTime, holidays: Set<LocalDate> = emptySet()): Long =
        Alarm.nextTriggerMillis(alarm, now, holidays)
            ?: throw AssertionError("expected a trigger for $alarm from $now")

    @Test
    fun `the trigger lands exactly on the hour and minute that were set`() {
        val alarm = Alarm(hour = 7, minute = 30)
        val now = LocalDate.of(2026, 12, 29).atTime(6, 0).atZone(kolkata)
        val fired = Instant.ofEpochMilli(trigger(alarm, now)).atZone(kolkata)
        assertEquals(7, fired.hour)
        assertEquals(30, fired.minute)
        assertEquals(0, fired.second)
        assertEquals(0, fired.nano)
        assertEquals(LocalDate.of(2026, 12, 29), fired.toLocalDate())
    }

    @Test
    fun `an alarm at 23-59 on the last day of the year rings on new year`() {
        val alarm = Alarm(hour = 23, minute = 59)
        val now = LocalDate.of(2026, 12, 31).atTime(23, 0).atZone(kolkata)
        val fired = Instant.ofEpochMilli(trigger(alarm, now)).atZone(kolkata)
        assertEquals(LocalDate.of(2026, 12, 31), fired.toLocalDate())
        assertEquals(23, fired.hour)
        assertEquals(59, fired.minute)

        // One minute later the same alarm is due on 1 January 2027.
        val after = LocalDate.of(2026, 12, 31).atTime(23, 59).atZone(kolkata)
        val next = Instant.ofEpochMilli(trigger(alarm, after)).atZone(kolkata)
        assertEquals(LocalDate.of(2027, 1, 1), next.toLocalDate())
        assertEquals(23, next.hour)
    }

    @Test
    fun `an alarm whose time falls in the spring-forward gap still rings`() {
        // Berlin skips 02:00-03:00 on 29 March 2026; an alarm at 02:30 has no
        // 02:30 that day, so it resolves to 03:30 rather than throwing or
        // silently landing a day out.
        val berlin = ZoneId.of("Europe/Berlin")
        val alarm = Alarm(hour = 2, minute = 30)
        val now = LocalDate.of(2026, 3, 28).atTime(12, 0).atZone(berlin)
        val fired = Instant.ofEpochMilli(trigger(alarm, now)).atZone(berlin)
        assertEquals(LocalDate.of(2026, 3, 29), fired.toLocalDate())
        assertEquals(3, fired.hour)
        assertEquals(30, fired.minute)
        assertTrue("trigger must be after now", fired.toInstant().toEpochMilli() > now.toInstant().toEpochMilli())
    }

    @Test
    fun `an alarm in the autumn overlap rings at the first occurrence`() {
        // Berlin repeats 02:00-03:00 on 25 October 2026. The first 02:30 is the
        // one the user means, so that is the one that fires.
        val berlin = ZoneId.of("Europe/Berlin")
        val alarm = Alarm(hour = 2, minute = 30)
        val now = LocalDate.of(2026, 10, 25).atTime(0, 0).atZone(berlin)
        val fired = Instant.ofEpochMilli(trigger(alarm, now)).atZone(berlin)
        assertEquals(LocalDate.of(2026, 10, 25), fired.toLocalDate())
        assertEquals(2, fired.hour)
        assertEquals(30, fired.minute)
        // First occurrence: offset is still +02:00, not the +01:00 after the shift.
        assertEquals(2, fired.offset.totalSeconds / 3600)
    }

    @Test
    fun `the trigger is always in the future and always reads the set time`() {
        val alarm = Alarm(hour = 6, minute = 45)
        val day = LocalDate.of(2026, 12, 29)
        // Sweep "now" across the whole day, minute by minute.
        for (minuteOfDay in 0 until 24 * 60) {
            val now = day.atStartOfDay(kolkata).plusMinutes(minuteOfDay.toLong())
            val fired = Instant.ofEpochMilli(trigger(alarm, now)).atZone(kolkata)
            assertTrue(
                "trigger at ${fired.toLocalTime()} must be after $now",
                fired.toInstant().isAfter(now.toInstant()),
            )
            assertEquals(6, fired.hour)
            assertEquals(45, fired.minute)
            assertTrue(
                "trigger must be within 25 hours of now",
                fired.toInstant().toEpochMilli() - now.toInstant().toEpochMilli() <= 25 * 3600_000L,
            )
        }
    }

    @Test
    fun `a weekday alarm never fires on a day it was not set for`() {
        val alarm = Alarm(hour = 7, minute = 0, repeatDays = setOf(1, 2, 3, 4, 5))
        val saturday = LocalDate.of(2026, 12, 26)
        val now = saturday.atTime(6, 0).atZone(kolkata)
        val fired = Instant.ofEpochMilli(trigger(alarm, now)).atZone(kolkata)
        assertEquals(LocalDate.of(2026, 12, 28), fired.toLocalDate()) // Monday
        assertEquals(7, fired.hour)
    }

    @Test
    fun `skipping a holiday moves the alarm to the next allowed day, same time`() {
        val alarm = Alarm(hour = 7, minute = 0, repeatDays = setOf(1, 2, 3, 4, 5, 6, 7), skipHolidays = true)
        val tomorrow = LocalDate.of(2026, 12, 30)
        val now = LocalDate.of(2026, 12, 29).atTime(20, 0).atZone(kolkata)
        val fired = Instant.ofEpochMilli(trigger(alarm, now, holidays = setOf(tomorrow))).atZone(kolkata)
        assertEquals(LocalDate.of(2026, 12, 31), fired.toLocalDate())
        assertEquals(7, fired.hour)
    }
}

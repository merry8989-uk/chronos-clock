package com.osintgram.chronos.interval

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** When the interval reminder should fire, and when it should not. */
class IntervalLogicTest {

    private val zone = ZoneId.of("Asia/Kolkata")

    private fun at(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant().toEpochMilli()

    private val day = LocalDate.of(2026, 12, 28)

    private fun config(
        interval: Int = 45,
        startHour: Int = 9,
        endHour: Int = 21,
        enabled: Boolean = true,
    ) = IntervalConfig(
        intervalMinutes = interval,
        startHour = startHour,
        startMinute = 0,
        endHour = endHour,
        endMinute = 0,
        enabled = enabled,
    )

    @Test
    fun `before the window opens the next reminder is the opening time`() {
        val next = IntervalLogic.nextTrigger(at(day, 7), config(), zone)
        assertEquals(at(day, 9), next)
    }

    @Test
    fun `inside the window the next reminder is one interval later`() {
        val next = IntervalLogic.nextTrigger(at(day, 10), config(), zone)
        assertEquals(at(day, 10, 45), next)
    }

    @Test
    fun `a reminder that would land past the window waits for tomorrow`() {
        val next = IntervalLogic.nextTrigger(at(day, 20, 30), config(), zone)
        assertEquals(at(day.plusDays(1), 9), next)
    }

    @Test
    fun `a reminder landing exactly on the closing time still fires`() {
        val next = IntervalLogic.nextTrigger(at(day, 20, 15), config(), zone)
        assertEquals(at(day, 21), next)
    }

    @Test
    fun `after the window the next reminder is tomorrow's opening time`() {
        val next = IntervalLogic.nextTrigger(at(day, 22), config(), zone)
        assertEquals(at(day.plusDays(1), 9), next)
    }

    @Test
    fun `a window that runs past midnight is treated as one window`() {
        val night = config(interval = 30, startHour = 22, endHour = 6)
        assertEquals(at(day, 22, 30), IntervalLogic.nextTrigger(at(day, 22), night, zone))
        // 02:00 is inside the overnight window, so it is simply 30 minutes later.
        assertEquals(at(day, 2, 30), IntervalLogic.nextTrigger(at(day, 2), night, zone))
        // 06:30 is past it; the next is tonight's opening.
        assertEquals(at(day, 22), IntervalLogic.nextTrigger(at(day, 6, 30), night, zone))
    }

    @Test
    fun `an off reminder has no next trigger`() {
        assertNull(IntervalLogic.nextTrigger(at(day, 10), config(enabled = false), zone))
    }

    @Test
    fun `an unusable config has no next trigger`() {
        assertNull(IntervalLogic.nextTrigger(at(day, 10), config(interval = 0), zone))
    }

    @Test
    fun `times read the way the app writes them`() {
        assertEquals("9:00 am", IntervalLogic.clock(9, 0))
        assertEquals("12:00 pm", IntervalLogic.clock(12, 0))
        assertEquals("12:05 am", IntervalLogic.clock(0, 5))
        assertEquals("9:00 pm", IntervalLogic.clock(21, 0))
        assertEquals("9:00 am – 9:00 pm", IntervalLogic.windowLabel(config()))
    }
}

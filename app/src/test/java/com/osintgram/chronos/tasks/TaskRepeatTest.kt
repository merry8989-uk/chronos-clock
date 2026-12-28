package com.osintgram.chronos.tasks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Custom repeat: every N minutes, hours, days, weeks or months. */
class TaskRepeatTest {

    private val zone = ZoneId.of("Asia/Kolkata")

    private fun due(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant().toEpochMilli()

    private fun task(
        dueAt: Long,
        repeat: String,
        every: Int = 0,
        unit: String = "day",
    ) = Task(
        id = 1,
        title = "Test",
        dueAt = dueAt,
        repeat = repeat,
        repeatEvery = every,
        repeatUnit = unit,
    )

    private val day = LocalDate.of(2026, 12, 28)

    @Test
    fun `every hour moves one hour on`() {
        val t = task(due(day, 9), Task.REPEAT_CUSTOM, every = 1, unit = "hour")
        assertEquals(due(day, 10), TaskLogic.nextOccurrence(t))
    }

    @Test
    fun `every three hours crosses into the next day`() {
        val t = task(due(day, 22), Task.REPEAT_CUSTOM, every = 3, unit = "hour")
        assertEquals(due(day.plusDays(1), 1), TaskLogic.nextOccurrence(t))
    }

    @Test
    fun `every fifteen minutes moves fifteen minutes on`() {
        val t = task(due(day, 9, 30), Task.REPEAT_CUSTOM, every = 15, unit = "minute")
        assertEquals(due(day, 9, 45), TaskLogic.nextOccurrence(t))
    }

    @Test
    fun `every two weeks and every month`() {
        val weeks = task(due(day, 9), Task.REPEAT_CUSTOM, every = 2, unit = "week")
        assertEquals(due(day.plusWeeks(2), 9), TaskLogic.nextOccurrence(weeks))
        val months = task(due(day, 9), Task.REPEAT_CUSTOM, every = 1, unit = "month")
        assertEquals(due(day.plusMonths(1), 9), TaskLogic.nextOccurrence(months))
    }

    @Test
    fun `a custom repeat with no count has no next occurrence`() {
        val t = task(due(day, 9), Task.REPEAT_CUSTOM, every = 0, unit = "hour")
        assertNull(TaskLogic.nextOccurrence(t))
    }

    @Test
    fun `the fixed repeats still work`() {
        assertEquals(due(day.plusDays(1), 9), TaskLogic.nextOccurrence(task(due(day, 9), Task.REPEAT_DAILY)))
        assertEquals(due(day.plusWeeks(1), 9), TaskLogic.nextOccurrence(task(due(day, 9), Task.REPEAT_WEEKLY)))
        assertEquals(due(day.plusMonths(1), 9), TaskLogic.nextOccurrence(task(due(day, 9), Task.REPEAT_MONTHLY)))
        assertNull(TaskLogic.nextOccurrence(task(due(day, 9), Task.REPEAT_NONE)))
    }

    @Test
    fun `the repeat reads as a sentence`() {
        assertEquals("every hour", TaskLogic.repeatLabel(task(due(day, 9), Task.REPEAT_CUSTOM, 1, "hour")))
        assertEquals("every 2 hours", TaskLogic.repeatLabel(task(due(day, 9), Task.REPEAT_CUSTOM, 2, "hour")))
        assertEquals("every 3 days", TaskLogic.repeatLabel(task(due(day, 9), Task.REPEAT_CUSTOM, 3, "day")))
        assertEquals("every day", TaskLogic.repeatLabel(task(due(day, 9), Task.REPEAT_DAILY)))
        assertEquals("", TaskLogic.repeatLabel(task(due(day, 9), Task.REPEAT_NONE)))
    }
}

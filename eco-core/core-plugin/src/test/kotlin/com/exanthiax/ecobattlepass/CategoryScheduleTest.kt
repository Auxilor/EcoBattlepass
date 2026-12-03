package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.quests.model.CategorySchedule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.ZoneOffset

class CategoryScheduleTest {
    private val start = LocalDateTime.of(2026, 1, 1, 0, 0)
    private val hour = 3_600_000L

    @Test
    fun `open between start and end`() {
        val schedule = CategorySchedule(start, start.plusDays(1), hour)

        assertTrue(schedule.isOpen(start.plusHours(1)))
        assertFalse(schedule.isOpen(start.plusDays(2)))
        assertFalse(schedule.isOpen(start.minusHours(1)))
    }

    @Test
    fun `no end stays open`() {
        assertTrue(CategorySchedule(start, null, hour).isOpen(start.plusYears(1)))
    }

    @Test
    fun `counts whole intervals`() {
        assertEquals(2, CategorySchedule(start, null, hour).elapsedIntervals(start.plusMinutes(150)))
    }

    @Test
    fun `no reset never resets`() {
        val schedule = CategorySchedule(start, null, 0)

        assertEquals(0, schedule.elapsedIntervals(start.plusDays(3)))
        assertNull(schedule.nextReset(start.plusDays(3)))
    }

    @Test
    fun `next reset after now`() {
        val schedule = CategorySchedule(start, null, hour)

        assertEquals(start.plusHours(3), schedule.nextReset(start.plusMinutes(150)))
    }

    @Test
    fun `inactive counts to start`() {
        assertEquals("start", CategorySchedule(start, null, hour).statusKey(start.minusDays(1), false))
    }

    @Test
    fun `reset before end`() {
        assertEquals("reset", CategorySchedule(start, start.plusDays(1), hour).statusKey(start.plusMinutes(5), true))
    }

    @Test
    fun `end before reset`() {
        val schedule = CategorySchedule(start, start.plusMinutes(30), hour)

        assertEquals("end", schedule.statusKey(start.plusMinutes(5), true))
    }

    @Test
    fun `no reset and no end`() {
        assertEquals("none", CategorySchedule(start, null, 0).statusKey(start.plusMinutes(5), true))
    }

    @Test
    fun `millis left to reset`() {
        val schedule = CategorySchedule(start, null, hour)
        val now = start.plusMinutes(30)
        val nowMillis = now.toInstant(ZoneOffset.UTC).toEpochMilli()

        assertEquals(hour / 2, schedule.millisLeft(now, true, ZoneOffset.UTC, nowMillis))
    }
}

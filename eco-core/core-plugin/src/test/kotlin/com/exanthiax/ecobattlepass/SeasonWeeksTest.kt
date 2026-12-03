package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.passes.model.PassSchedule
import com.exanthiax.ecobattlepass.passes.model.SeasonStatus
import com.exanthiax.ecobattlepass.passes.model.SeasonWeek
import com.exanthiax.ecobattlepass.passes.model.SeasonWeeks
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class SeasonWeeksTest {
    private val start = LocalDateTime.of(2026, 1, 1, 0, 0)
    private val schedule = PassSchedule(start = start, end = start.plusWeeks(4))

    private fun week(number: Int, active: Boolean) = SeasonWeek(
        number = number,
        start = start.plusWeeks(number - 1L),
        end = start.plusWeeks(number.toLong()),
        active = active
    )

    @Test
    fun `before season not started`() {
        assertEquals(SeasonStatus.NotStarted, SeasonWeeks.currentWeek(start.minusDays(1), schedule, emptyList()))
    }

    @Test
    fun `after season finished`() {
        assertEquals(SeasonStatus.Finished, SeasonWeeks.currentWeek(start.plusWeeks(5), schedule, emptyList()))
    }

    @Test
    fun `active week is current`() {
        val weeks = listOf(week(1, false), week(2, true))

        assertEquals(SeasonStatus.Week(2), SeasonWeeks.currentWeek(start.plusDays(8), schedule, weeks))
    }

    @Test
    fun `last ended week if none on`() {
        val weeks = listOf(week(1, false), week(2, false), week(3, false))

        assertEquals(SeasonStatus.Week(1), SeasonWeeks.currentWeek(start.plusDays(8), schedule, weeks))
    }

    @Test
    fun `no weeks yet is waiting`() {
        val weeks = listOf(week(2, false))

        assertEquals(SeasonStatus.WaitingForWeek, SeasonWeeks.currentWeek(start.plusDays(1), schedule, weeks))
    }

    @Test
    fun `no later week is finished`() {
        val weeks = listOf(week(1, true))

        assertEquals(SeasonStatus.Finished, SeasonWeeks.timeToNextWeek(start.plusDays(1), schedule, weeks))
    }

    @Test
    fun `next week is counted down`() {
        val now = LocalDateTime.now()
        val weeks = listOf(SeasonWeek(number = 2, start = now.plusDays(1), end = null, active = false))

        val status = SeasonWeeks.timeToNextWeek(
            now,
            PassSchedule(start = now.minusDays(1), end = now.plusDays(9)),
            weeks
        )

        assertTrue(status is SeasonStatus.NextWeekIn)
    }
}

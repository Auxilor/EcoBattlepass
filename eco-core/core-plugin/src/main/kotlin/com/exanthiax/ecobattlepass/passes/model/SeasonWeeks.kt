package com.exanthiax.ecobattlepass.passes.model

import java.time.LocalDateTime
import java.time.ZoneId

/** Works out the week placeholders of a battle pass season. */
object SeasonWeeks {
    fun currentWeek(now: LocalDateTime, schedule: PassSchedule, weeks: List<SeasonWeek>): SeasonStatus {
        outsideSeason(now, schedule)?.let { return it }

        val active = weeks.filter { it.active }.maxByOrNull { it.number }
        val ended = weeks.filter { week -> week.end != null && now.isAfter(week.end) }

        return when {
            active != null -> SeasonStatus.Week(active.number)
            ended.size == weeks.size -> SeasonStatus.Finished
            else -> ended.maxByOrNull { it.number }?.let { SeasonStatus.Week(it.number) } ?: SeasonStatus.WaitingForWeek
        }
    }

    fun timeToNextWeek(now: LocalDateTime, schedule: PassSchedule, weeks: List<SeasonWeek>): SeasonStatus =
        outsideSeason(now, schedule)
            ?: weeks.filter { it.start.isAfter(now) }
                .minByOrNull { it.start }
                ?.let { SeasonStatus.NextWeekIn(millisUntil(it.start)) }
            ?: SeasonStatus.Finished

    fun timeToSeasonEnd(now: LocalDateTime, schedule: PassSchedule): SeasonStatus =
        outsideSeason(now, schedule) ?: SeasonStatus.EndsIn(millisUntil(schedule.end))

    private fun outsideSeason(now: LocalDateTime, schedule: PassSchedule): SeasonStatus? = when {
        now.isBefore(schedule.start) -> SeasonStatus.NotStarted
        now.isAfter(schedule.end) -> SeasonStatus.Finished
        else -> null
    }

    private fun millisUntil(time: LocalDateTime): Long =
        (time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - System.currentTimeMillis()).coerceAtLeast(0)
}

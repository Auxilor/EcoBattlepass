package com.exanthiax.ecobattlepass.quests.model

import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.math.min

/** When a category is open, and how often its quests reset; [resetMillis] of 0 or less never resets. */
data class CategorySchedule(
    val start: LocalDateTime,
    val end: LocalDateTime?,
    val resetMillis: Long
) {
    fun isOpen(now: LocalDateTime): Boolean = now.isAfter(start) && (end == null || now.isBefore(end))

    /** Whole reset intervals since [start]. */
    fun elapsedIntervals(now: LocalDateTime): Long {
        val elapsed = Duration.between(start, now).toMillis()
        return if (resetMillis <= 0 || elapsed <= 0) 0 else elapsed / resetMillis
    }

    fun nextReset(now: LocalDateTime): LocalDateTime? =
        if (resetMillis <= 0) null else start.plus(Duration.ofMillis((elapsedIntervals(now) + 1) * resetMillis))

    /** What the category timer counts down to: `start`, `reset`, `end`, or `none`. */
    fun statusKey(now: LocalDateTime, active: Boolean): String {
        val reset = nextReset(now)

        return when {
            !active -> "start"
            reset != null && (end == null || reset.isBefore(end)) -> "reset"
            end != null -> "end"
            else -> "none"
        }
    }

    /** Milliseconds until whatever [statusKey] names, from [nowMillis]; a closed category counts down to [unlock]. */
    fun millisLeft(
        now: LocalDateTime,
        active: Boolean,
        offset: ZoneOffset,
        nowMillis: Long,
        unlock: LocalDateTime = start
    ): Long {
        val endMillis = end?.toInstant(offset)?.toEpochMilli() ?: Long.MAX_VALUE
        val reset = nextReset(now)

        val target = when {
            !active -> unlock.toInstant(offset).toEpochMilli()
            reset != null -> min(a = reset.toInstant(offset).toEpochMilli(), b = endMillis)
            else -> endMillis
        }

        return target - nowMillis
    }
}

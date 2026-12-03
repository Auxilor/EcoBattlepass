package com.exanthiax.ecobattlepass.passes.model

import java.time.LocalDateTime

/** When a battle pass season runs. */
data class PassSchedule(val start: LocalDateTime, val end: LocalDateTime) {
    fun isActive(now: LocalDateTime): Boolean = now.isAfter(start) && now.isBefore(end)
}

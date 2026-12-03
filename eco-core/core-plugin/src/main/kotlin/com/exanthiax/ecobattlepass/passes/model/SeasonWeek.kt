package com.exanthiax.ecobattlepass.passes.model

import java.time.LocalDateTime

/** A category with a priority above 0, counted as a week of its battle pass season. */
data class SeasonWeek(
    val number: Int,
    val start: LocalDateTime,
    val end: LocalDateTime?,
    val active: Boolean
)

package com.exanthiax.ecobattlepass.passes.model

/** Where a battle pass season is, as its week placeholders show it. */
sealed interface SeasonStatus {
    data object NotStarted : SeasonStatus

    data object Finished : SeasonStatus

    data object WaitingForWeek : SeasonStatus

    data class Week(val number: Int) : SeasonStatus

    data class NextWeekIn(val millis: Long) : SeasonStatus

    data class EndsIn(val millis: Long) : SeasonStatus
}

package com.exanthiax.ecobattlepass.api.pass

/** Which sides of a tier a player has claimed. */
enum class ReceivedTierState {
    /** Both tracks claimed. */
    RECEIVED,
    /** Only the free track claimed. */
    RECEIVED_FREE,
    /** Only the premium track claimed. */
    RECEIVED_PREMIUM,
    /** Nothing claimed. */
    NOT_RECEIVED
}

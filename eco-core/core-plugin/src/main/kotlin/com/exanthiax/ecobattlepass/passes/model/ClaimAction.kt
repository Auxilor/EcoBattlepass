package com.exanthiax.ecobattlepass.passes.model

/** What claiming one tier does. */
enum class ClaimAction {
    BOTH,
    FREE,
    PREMIUM,
    ALREADY_CLAIMED,
    NO_PREMIUM,
    INVALID_TRACK
}

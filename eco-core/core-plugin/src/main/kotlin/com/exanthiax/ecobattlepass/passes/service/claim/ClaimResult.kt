package com.exanthiax.ecobattlepass.passes.service.claim

/** What a claim command did. */
data class ClaimResult(val outcome: ClaimOutcome, val claimed: Int = 0)

enum class ClaimOutcome {
    CLAIMED,
    TIER_NOT_FOUND,
    NOT_UNLOCKED,
    ALREADY_CLAIMED,
    NO_PREMIUM,
    INVALID_TRACK,
    NOTHING_TO_CLAIM
}

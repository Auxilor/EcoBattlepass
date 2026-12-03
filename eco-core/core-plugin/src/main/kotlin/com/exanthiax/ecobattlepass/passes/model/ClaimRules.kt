package com.exanthiax.ecobattlepass.passes.model

import com.exanthiax.ecobattlepass.api.pass.ReceivedTierState

/** Decides what a claim of one unlocked tier does, for the `free`, `premium` or no track. */
object ClaimRules {
    fun decide(state: ReceivedTierState, track: String?, hasPremium: Boolean): ClaimAction = when (track) {
        null -> either(state, hasPremium)
        "free" -> if (state.hasFree()) ClaimAction.ALREADY_CLAIMED else ClaimAction.FREE
        "premium" -> premium(state, hasPremium)
        else -> ClaimAction.INVALID_TRACK
    }

    private fun either(state: ReceivedTierState, hasPremium: Boolean): ClaimAction = when (state) {
        ReceivedTierState.RECEIVED -> ClaimAction.ALREADY_CLAIMED
        ReceivedTierState.RECEIVED_FREE -> if (hasPremium) ClaimAction.PREMIUM else ClaimAction.ALREADY_CLAIMED
        ReceivedTierState.RECEIVED_PREMIUM -> ClaimAction.FREE
        ReceivedTierState.NOT_RECEIVED -> ClaimAction.BOTH
    }

    private fun premium(state: ReceivedTierState, hasPremium: Boolean): ClaimAction = when {
        !hasPremium -> ClaimAction.NO_PREMIUM
        state.hasPremium() -> ClaimAction.ALREADY_CLAIMED
        else -> ClaimAction.PREMIUM
    }

    private fun ReceivedTierState.hasFree() =
        this == ReceivedTierState.RECEIVED || this == ReceivedTierState.RECEIVED_FREE

    private fun ReceivedTierState.hasPremium() =
        this == ReceivedTierState.RECEIVED || this == ReceivedTierState.RECEIVED_PREMIUM
}

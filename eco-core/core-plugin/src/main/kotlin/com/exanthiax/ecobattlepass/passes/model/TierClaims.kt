package com.exanthiax.ecobattlepass.passes.model

import com.exanthiax.ecobattlepass.api.pass.ReceivedTierState

/** Reads and updates a player's received tiers list. */
object TierClaims {
    fun state(
        received: Collection<String>,
        ids: TierSaveIds,
        hasFreeRewards: Boolean,
        hasPremiumRewards: Boolean
    ): ReceivedTierState {
        val hasFree = ids.free in received
        val hasPremium = ids.premium in received

        return when {
            ids.full in received || hasFree && hasPremium -> ReceivedTierState.RECEIVED
            hasFree -> if (hasPremiumRewards) ReceivedTierState.RECEIVED_FREE else ReceivedTierState.RECEIVED
            hasPremium -> if (hasFreeRewards) ReceivedTierState.RECEIVED_PREMIUM else ReceivedTierState.RECEIVED
            else -> ReceivedTierState.NOT_RECEIVED
        }
    }

    /** After claiming both sides: the whole tier for a premium player, the free side otherwise. */
    fun afterClaimingBoth(received: List<String>, ids: TierSaveIds, premium: Boolean): List<String> =
        received - ids.free - ids.premium + if (premium) ids.full else ids.free

    fun afterClaimingPremium(received: List<String>, ids: TierSaveIds): List<String> =
        if (ids.free in received) received - ids.free + ids.full else received + ids.premium

    fun afterClaimingFree(received: List<String>, ids: TierSaveIds): List<String> =
        if (ids.premium in received) received - ids.premium + ids.full else received + ids.free
}

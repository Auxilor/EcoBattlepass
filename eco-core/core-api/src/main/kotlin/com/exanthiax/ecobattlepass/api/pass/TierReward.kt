package com.exanthiax.ecobattlepass.api.pass

import com.exanthiax.ecobattlepass.api.reward.Reward

/** A reward on one track of a tier. */
interface TierReward {
    val type: TierType

    val reward: Reward
}

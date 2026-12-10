package com.exanthiax.ecobattlepass.api.pass

import com.exanthiax.ecobattlepass.api.reward.Reward

/** A reward on one track of a tier. */
interface TierReward {
    /** The track the reward is on. */
    val type: TierType

    /** The reward given. */
    val reward: Reward
}

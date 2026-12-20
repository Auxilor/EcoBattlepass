package wiki.ecohub.ecobattlepass.api.pass

import wiki.ecohub.ecobattlepass.api.reward.Reward

/** A reward on one track of a tier. */
interface TierReward {
    /** The track the reward is on. */
    val type: TierType

    /** The reward given. */
    val reward: Reward
}

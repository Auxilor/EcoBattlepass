package com.exanthiax.ecobattlepass.api.pass

/** One tier of a battle pass. */
interface BattlePassTier {
    /** The tier number, starting at 1. */
    val number: Int

    /** The rewards on both tracks. */
    val rewards: List<TierReward>
}

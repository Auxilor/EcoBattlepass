package com.exanthiax.ecobattlepass.api.pass

/** One tier of a battle pass. */
interface BattlePassTier {
    val number: Int

    /** The rewards on both tracks. */
    val rewards: List<TierReward>
}

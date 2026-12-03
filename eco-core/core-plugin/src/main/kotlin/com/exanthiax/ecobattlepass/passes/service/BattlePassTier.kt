package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.passes.model.TierSaveIds
import com.exanthiax.ecobattlepass.passes.model.TierType
import wiki.ecohub.config.Config

/**
 * One tier of a battle pass. A transient tier has no config of its own: it fills a level the
 * config skips.
 */
class BattlePassTier(
    val number: Int,
    val rewards: List<TierReward>,
    /** The tier's config, read by the tiers menu for per-tier display overrides. */
    val config: Config,
    val transient: Boolean
) {
    val saveIds = TierSaveIds(number)

    fun hasRewards(type: TierType): Boolean = rewards.any { it.type == type }

    override fun equals(other: Any?): Boolean = other is BattlePassTier && other.number == number

    override fun hashCode(): Int = number

    override fun toString(): String = "BattlePassTier(number=$number)"

    companion object {
        fun empty(number: Int): BattlePassTier =
            BattlePassTier(number, emptyList(), Config.builder().add("tier", number), transient = true)
    }
}

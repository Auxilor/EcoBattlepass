package com.exanthiax.ecobattlepass.rewards.service

import com.exanthiax.ecobattlepass.api.reward.Reward as RewardApi
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.rules.chain.Chain

/** One loaded reward config. */
class Reward(
    override val id: String,
    /** The configured name, unformatted. */
    override val displayName: String,
    /** The configured reward lore, unformatted. */
    override val lore: List<String>,
    val effects: Chain?
) : RewardApi, KRegistrable {
    override fun equals(other: Any?): Boolean = other is Reward && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Reward(id='$id')"
}

package com.exanthiax.ecobattlepass.api.reward

import org.bukkit.entity.Player

/** Looks up and gives rewards. */
interface RewardsManager {
    /**
     * Get every reward.
     *
     * @return The rewards.
     */
    fun getRewards(): Collection<Reward>

    /**
     * Get a reward by id.
     *
     * @param id The id.
     * @return The reward, or null if there is none.
     */
    fun getReward(id: String): Reward?

    /** Gives [reward] through the reward events. @return False if the pre-reward event was cancelled. */
    fun grant(player: Player, reward: Reward): Boolean
}

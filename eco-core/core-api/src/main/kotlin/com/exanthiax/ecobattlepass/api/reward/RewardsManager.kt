package com.exanthiax.ecobattlepass.api.reward

import org.bukkit.entity.Player

interface RewardsManager {
    fun getRewards(): Collection<Reward>

    fun getReward(id: String): Reward?

    /** Gives [reward] through the reward events. @return False if the pre-reward event was cancelled. */
    fun grant(player: Player, reward: Reward): Boolean
}

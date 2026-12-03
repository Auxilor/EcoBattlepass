package com.exanthiax.ecobattlepass.rewards.service

import com.exanthiax.ecobattlepass.api.event.PlayerPostRewardEvent
import com.exanthiax.ecobattlepass.api.event.PlayerPreRewardEvent
import com.exanthiax.ecobattlepass.core.event.EventDispatcher
import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.TriggerData

/** Reward lookups, and giving a reward to a player. */
class RewardService(
    private val rewards: ConfigDrivenRegistry<Reward>,
    private val events: EventDispatcher
) {
    fun getRewards(): Collection<Reward> = rewards.all()

    fun getReward(id: String): Reward? = rewards.find(id)

    /** @return False if [PlayerPreRewardEvent] was cancelled and nothing was given. */
    fun grant(player: Player, reward: Reward): Boolean {
        if (!events.dispatch(PlayerPreRewardEvent(player, reward))) {
            return false
        }

        reward.effects?.trigger(
            player.toDispatcher(),
            TriggerData(
                player = player,
                dispatcher = player.toDispatcher(),
                value = 1.0,
                text = reward.id
            )
        )

        events.dispatch(PlayerPostRewardEvent(player, reward))

        return true
    }
}

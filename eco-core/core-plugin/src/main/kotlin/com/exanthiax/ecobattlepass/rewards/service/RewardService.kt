package com.exanthiax.ecobattlepass.rewards.service

import com.exanthiax.ecobattlepass.api.event.PlayerPostRewardEvent
import com.exanthiax.ecobattlepass.api.event.PlayerPreRewardEvent
import com.exanthiax.ecobattlepass.api.reward.Reward as RewardApi
import com.exanthiax.ecobattlepass.api.reward.RewardsManager
import com.exanthiax.ecobattlepass.core.event.EventDispatcher
import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.TriggerData

/** Reward lookups, and giving a reward to a player. */
class RewardService(
    private val rewards: ConfigDrivenRegistry<Reward>,
    private val events: EventDispatcher
) : RewardsManager {
    override fun getRewards(): Collection<Reward> = rewards.all()

    override fun getReward(id: String): Reward? = rewards.find(id)

    /** @return False if [PlayerPreRewardEvent] was cancelled and nothing was given. */
    override fun grant(player: Player, reward: RewardApi): Boolean {
        val loaded = requireNotNull(getReward(reward.id)) { "Reward ${reward.id} is not loaded" }

        if (!events.dispatch(PlayerPreRewardEvent(player, loaded))) {
            return false
        }

        loaded.effects?.trigger(
            player.toDispatcher(),
            TriggerData(
                player = player,
                dispatcher = player.toDispatcher(),
                value = 1.0,
                text = loaded.id
            )
        )

        events.dispatch(PlayerPostRewardEvent(player, loaded))

        return true
    }
}

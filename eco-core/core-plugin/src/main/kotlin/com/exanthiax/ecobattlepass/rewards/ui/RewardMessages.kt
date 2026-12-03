package com.exanthiax.ecobattlepass.rewards.ui

import com.exanthiax.ecobattlepass.api.event.PlayerPostRewardEvent
import com.exanthiax.ecobattlepass.rewards.service.Reward
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound

/** Tells the player about each reward they are given. */
class RewardMessages(private val plugin: EcoPlugin) : Listener {
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handleReward(event: PlayerPostRewardEvent) {
        val reward = event.reward as? Reward ?: return

        event.player.sendMessage(
            plugin.langYml.getMessage("reward-claim").replace(
                oldValue = "%reward%",
                newValue = reward.displayNameFor(event.player)
            )
        )
        PlayableSound.create(plugin.configYml.getSubsection("sound.reward-claim"))?.playTo(event.player)
    }
}

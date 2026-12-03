package com.exanthiax.ecobattlepass.passes.integration

import com.exanthiax.ecobattlepass.api.event.PlayerBPExpGainEvent
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Stops XP gains in a battle pass the player is at the max tier of. */
class MaxTierListener(private val store: PassProgressStore) : Listener {
    @EventHandler(priority = EventPriority.HIGHEST)
    fun handleBPExp(event: PlayerBPExpGainEvent) {
        val pass = event.battlepass as? BattlePass ?: return

        if (store.tier(event.player, pass) >= pass.maxTier) {
            event.isCancelled = true
        }
    }
}

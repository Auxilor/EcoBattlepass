package com.exanthiax.ecobattlepass.passes.integration

import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent

/** Gives players their premium flags as permissions while they are online. */
class PremiumListener(
    private val passes: BattlePassService,
    private val premium: PremiumService
) : Listener {
    @EventHandler
    fun applyPremiumOnJoin(event: PlayerJoinEvent) {
        premium.applyFlags(event.player, passes.getPasses())
    }

    @EventHandler
    fun clearPremiumOnQuit(event: PlayerQuitEvent) {
        premium.forget(event.player)
    }
}

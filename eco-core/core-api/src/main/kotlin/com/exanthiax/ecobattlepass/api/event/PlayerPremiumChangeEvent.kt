package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player's premium access to a battle pass was given ([premium] true) or taken away. */
class PlayerPremiumChangeEvent(
    player: Player,
    val battlepass: BattlePass,
    val premium: Boolean
) : PlayerEvent(player) {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

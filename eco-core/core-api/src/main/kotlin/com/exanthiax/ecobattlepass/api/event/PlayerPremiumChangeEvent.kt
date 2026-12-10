package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player's premium access to a battle pass was given ([premium] true) or taken away. */
class PlayerPremiumChangeEvent(
    player: Player,
    /** The battle pass. */
    val battlepass: BattlePass,
    /** True if premium was given, false if taken away. */
    val premium: Boolean
) : PlayerEvent(player) {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        private val handlerList = HandlerList()

        /** Bukkit's static handler list lookup. */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

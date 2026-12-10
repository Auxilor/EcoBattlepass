package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reaches [level] in a battle pass. Cancelling keeps them on their current tier. */
open class PlayerTierLevelUpEvent(
    player: Player,
    /** The battle pass. */
    val battlepass: BattlePass,
    /** The tier being reached. */
    val level: Int
) : PlayerEvent(player), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        private val handlerList = HandlerList()

        /** Bukkit's static handler list lookup. */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

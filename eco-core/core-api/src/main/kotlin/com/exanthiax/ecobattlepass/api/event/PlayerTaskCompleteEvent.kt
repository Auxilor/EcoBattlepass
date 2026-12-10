package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.quest.ActiveTask
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reaches the XP a task needs. Cancelling leaves the task incomplete. */
class PlayerTaskCompleteEvent(
    player: Player,
    /** The task that was completed. */
    val task: ActiveTask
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

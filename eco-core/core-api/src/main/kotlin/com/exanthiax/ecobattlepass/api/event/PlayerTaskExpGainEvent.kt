package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.quest.ActiveTask
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player gains task XP from the task's counters; [amount] may be changed. */
class PlayerTaskExpGainEvent(
    player: Player,
    val task: ActiveTask,
    var amount: Double
) : PlayerEvent(player), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

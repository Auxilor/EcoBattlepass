package com.exanthiax.ecobattlepass.api.events

import com.exanthiax.ecobattlepass.battlepass.BattlePass
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.modules.progression.XpGainEvent

class PlayerBPExpGainEvent(player: Player,
                           val battlepass: BattlePass,
                           var amount: Double,
                           val isMultiply: Boolean): PlayerEvent(player), Cancellable, XpGainEvent<BattlePass> {
    override val levelled: BattlePass
        get() = battlepass

    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }

    private var cancelled = false

    override fun isCancelled(): Boolean {
        return cancelled
    }

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    override fun getHandlers(): HandlerList {
        return handlerList
    }

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList {
            return handlerList
        }
    }
}
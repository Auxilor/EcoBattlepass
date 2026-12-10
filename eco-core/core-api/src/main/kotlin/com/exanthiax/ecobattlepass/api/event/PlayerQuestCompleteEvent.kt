package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.quest.ActiveQuest
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player completes every task of a quest. */
class PlayerQuestCompleteEvent(
    player: Player,
    /** The quest that was completed. */
    val quest: ActiveQuest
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

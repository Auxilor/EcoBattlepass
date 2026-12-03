package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.quest.ActiveQuest
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player completes every task of a quest. */
class PlayerQuestCompleteEvent(
    player: Player,
    val quest: ActiveQuest
) : PlayerEvent(player) {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

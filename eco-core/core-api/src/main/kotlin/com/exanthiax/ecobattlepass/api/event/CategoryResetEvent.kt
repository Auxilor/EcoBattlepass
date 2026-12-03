package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.quest.Category
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** A category's quests were reset and new tasks picked. Fired off the main thread. */
class CategoryResetEvent(
    val category: Category
) : Event(true) {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

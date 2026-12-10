package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.quest.Category
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** A category's quests were reset and new tasks picked. Fired off the main thread. */
class CategoryResetEvent(
    /** The category that was reset. */
    val category: Category
) : Event(true) {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        private val handlerList = HandlerList()

        /** Bukkit's static handler list lookup. */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

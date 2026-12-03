package com.exanthiax.ecobattlepass.quests.service.quest

import com.exanthiax.ecobattlepass.api.event.PlayerQuestCompleteEvent
import com.exanthiax.ecobattlepass.core.event.EventDispatcher
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.task.TaskStore
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.data.profile.Profile
import wiki.ecohub.game.entity.player.profile

/** Quest completion: marked complete, or every picked task complete. */
class QuestCompletionService(
    private val tasks: TaskStore,
    private val events: EventDispatcher
) {
    fun isCompleted(player: OfflinePlayer, quest: ActiveQuest): Boolean =
        player.profile.read(quest.keys.completed) || quest.tasks.all { tasks.isCompleted(player, it) }

    fun completedIn(player: OfflinePlayer, category: Category): Int = category.quests.count { isCompleted(player, it) }

    /** Marks the quest complete and fires [PlayerQuestCompleteEvent] once every picked task is complete. */
    fun check(player: Player, quest: ActiveQuest) {
        if (player.profile.read(quest.keys.completed) || !quest.tasks.all { tasks.isCompleted(player, it) }) {
            return
        }

        player.profile.write(quest.keys.completed, true)
        events.dispatch(PlayerQuestCompleteEvent(player, quest))
    }

    /** Clears the quest and the progress of every task it can pick. */
    fun reset(profile: Profile, quest: ActiveQuest) {
        profile.write(quest.keys.completed, false)
        quest.allTasks.forEach { tasks.reset(profile, it) }
    }
}

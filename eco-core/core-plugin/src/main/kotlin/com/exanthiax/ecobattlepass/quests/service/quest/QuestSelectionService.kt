package com.exanthiax.ecobattlepass.quests.service.quest

import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask
import wiki.ecohub.data.profile.ServerProfile

/** Picks the tasks of each quest in a category, kept on the server profile so they survive restarts. */
class QuestSelectionService {
    /** The saved pick if it still matches the quest's config, or else a new one, saved. */
    fun initial(quest: ActiveQuest): List<ActiveTask> = saved(quest) ?: pick(quest).also { save(quest, it) }

    fun pick(quest: ActiveQuest): List<ActiveTask> = quest.allTasks.shuffled().take(quest.definition.taskAmount)

    fun save(quest: ActiveQuest, tasks: List<ActiveTask>) {
        ServerProfile.load().write(quest.keys.selectedTasks, tasks.map { it.id })
    }

    private fun saved(quest: ActiveQuest): List<ActiveTask>? {
        val ids = ServerProfile.load().read(quest.keys.selectedTasks)
        val byId = quest.allTasks.associateBy { it.id }
        val matched = ids.mapNotNull { byId[it] }

        return matched.takeIf { ids.isNotEmpty() && it.size == ids.size && it.size == quest.definition.taskAmount }
    }
}

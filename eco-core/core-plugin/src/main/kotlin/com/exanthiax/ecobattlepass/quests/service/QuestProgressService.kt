package com.exanthiax.ecobattlepass.quests.service

import com.exanthiax.ecobattlepass.api.quest.ActiveQuest as ActiveQuestApi
import com.exanthiax.ecobattlepass.api.quest.ActiveTask as ActiveTaskApi
import com.exanthiax.ecobattlepass.api.quest.QuestProgressManager
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' quest and task progress, for the API. */
class QuestProgressService(
    private val categories: CategoryService,
    private val completion: QuestCompletionService,
    private val tasks: TaskProgressService
) : QuestProgressManager {
    override fun isCompleted(player: OfflinePlayer, quest: ActiveQuestApi): Boolean =
        completion.isCompleted(player, loaded(quest))

    override fun isCompleted(player: OfflinePlayer, task: ActiveTaskApi): Boolean =
        tasks.isCompleted(player, loaded(task))

    override fun getXp(player: OfflinePlayer, task: ActiveTaskApi): Double = tasks.progress(player, loaded(task))

    override fun giveXp(player: Player, task: ActiveTaskApi, amount: Double) {
        tasks.giveXp(player, loaded(task), amount)
    }

    override fun complete(player: Player, task: ActiveTaskApi) {
        tasks.complete(player, loaded(task))
    }

    override fun reset(player: OfflinePlayer, task: ActiveTaskApi) {
        tasks.reset(player, loaded(task))
    }

    private fun loaded(quest: ActiveQuestApi): ActiveQuest =
        requireNotNull(categories.getCategory(quest.categoryId)?.run { quests.find { it.id == quest.id } }) {
            "Quest ${quest.id} in category ${quest.categoryId} is not loaded"
        }

    private fun loaded(task: ActiveTaskApi): ActiveTask =
        requireNotNull(loaded(task.quest).allTasks.find { it.id == task.id }) {
            "Task ${task.id} of quest ${task.quest.id} is not loaded"
        }
}

package com.exanthiax.ecobattlepass.quests.service.quest

import com.exanthiax.ecobattlepass.api.quest.ActiveQuest as ActiveQuestApi
import com.exanthiax.ecobattlepass.core.persistence.QuestKeys
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask

/** A quest in one category, with every task it can pick and the ones currently picked. */
class ActiveQuest(
    val definition: BattleQuest,
    val category: Category,
    val keys: QuestKeys,
    taskFactory: (ActiveQuest, QuestTaskEntry) -> ActiveTask
) : ActiveQuestApi {
    override val id: String
        get() = definition.id

    override val categoryId: String
        get() = category.id

    /** One task for every entry of the quest, picked or not. */
    val allTasks: List<ActiveTask> = definition.entries.map { taskFactory(this, it) }

    @Volatile
    override var tasks: List<ActiveTask> = emptyList()
}

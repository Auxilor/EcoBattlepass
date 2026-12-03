package com.exanthiax.ecobattlepass.quests.service.quest

import com.exanthiax.ecobattlepass.api.pass.TierType
import com.exanthiax.ecobattlepass.api.quest.ActiveQuest as ActiveQuestApi
import com.exanthiax.ecobattlepass.core.persistence.QuestKeys
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask

/** A quest in one category, with every task it can pick and the ones currently picked. */
class ActiveQuest(
    val definition: BattleQuest,
    override val category: Category,
    val keys: QuestKeys,
    taskFactory: (ActiveQuest, QuestTaskEntry) -> ActiveTask
) : ActiveQuestApi {
    override val id: String
        get() = definition.id

    override val categoryId: String
        get() = category.id

    override val tier: TierType
        get() = definition.tier

    /** One task for every entry of the quest, picked or not. */
    val allTasks: List<ActiveTask> = definition.entries.map { taskFactory(this, it) }

    @Volatile
    override var tasks: List<ActiveTask> = emptyList()
}

package wiki.ecohub.ecobattlepass.quests.service.quest

import wiki.ecohub.ecobattlepass.api.pass.TierType
import wiki.ecohub.ecobattlepass.api.quest.ActiveQuest as ActiveQuestApi
import wiki.ecohub.ecobattlepass.core.persistence.QuestKeys
import wiki.ecohub.ecobattlepass.quests.service.category.Category
import wiki.ecohub.ecobattlepass.quests.service.task.ActiveTask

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

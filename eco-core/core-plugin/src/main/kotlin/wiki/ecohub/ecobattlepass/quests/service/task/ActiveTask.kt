package wiki.ecohub.ecobattlepass.quests.service.task

import wiki.ecohub.ecobattlepass.api.quest.ActiveTask as ActiveTaskApi
import wiki.ecohub.ecobattlepass.core.persistence.TaskKeys
import wiki.ecohub.ecobattlepass.quests.service.quest.ActiveQuest
import wiki.ecohub.rules.counter.Accumulator

/** A task in one quest and category, with its own copies of the task's XP gain counters. */
class ActiveTask(
    val definition: BattleTask,
    override val quest: ActiveQuest,
    override val requiredXp: Double,
    val keys: TaskKeys
) : ActiveTaskApi {
    private val counters = definition.counters.map { it.clone() }

    override val id: String
        get() = definition.id

    override val name: String
        get() = definition.name

    @Volatile
    var isBound = false
        private set

    fun bind(accumulator: Accumulator) {
        if (isBound) {
            return
        }

        counters.forEach { it.bind(accumulator) }
        isBound = true
    }

    fun unbind() {
        counters.forEach { it.unbind() }
        isBound = false
    }
}

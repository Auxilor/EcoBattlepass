package wiki.ecohub.ecobattlepass.quests.service.task

import wiki.ecohub.ecobattlepass.core.registry.ConfigDrivenRegistry

/** Task config lookups. */
class BattleTaskService(private val tasks: ConfigDrivenRegistry<BattleTask>) {
    fun getTasks(): Collection<BattleTask> = tasks.all()

    fun getTask(id: String): BattleTask? = tasks.find(id)
}

package com.exanthiax.ecobattlepass.quests.service.task

import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry

/** Task config lookups. */
class BattleTaskService(private val tasks: ConfigDrivenRegistry<BattleTask>) {
    fun getTasks(): Collection<BattleTask> = tasks.all()

    fun getTask(id: String): BattleTask? = tasks.find(id)
}

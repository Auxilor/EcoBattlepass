package com.exanthiax.ecobattlepass.quests.service.category

import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask

/** Category lookups. */
class CategoryService(private val categories: ConfigDrivenRegistry<Category>) {
    fun getCategories(): Collection<Category> = categories.all()

    fun getCategory(id: String): Category? = categories.find(id)

    /** The categories of [pass], by priority then id. */
    fun forPass(pass: BattlePass): List<Category> =
        getCategories().filter { it.pass == pass }
            .sortedWith(compareBy<Category> { it.display.priority }.thenBy { it.id })

    /** The quest with [questId] in a category of [pass]. */
    fun findQuest(pass: BattlePass, questId: String): ActiveQuest? =
        forPass(pass).asSequence().flatMap { it.quests }.firstOrNull { it.id.equals(questId, true) }

    /** The tasks currently picked for every quest in every category. */
    fun activeTasks(): Sequence<ActiveTask> =
        getCategories().asSequence().flatMap { it.quests }.flatMap { it.tasks }
}

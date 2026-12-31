package wiki.ecohub.ecobattlepass.quests.service.category

import wiki.ecohub.ecobattlepass.api.pass.BattlePass as BattlePassApi
import wiki.ecohub.ecobattlepass.api.quest.CategoriesManager
import wiki.ecohub.ecobattlepass.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.quests.service.quest.ActiveQuest
import wiki.ecohub.ecobattlepass.quests.service.task.ActiveTask

/** Category lookups. */
class CategoryService(private val categories: ConfigDrivenRegistry<Category>) : CategoriesManager {
    override fun getCategories(): Collection<Category> = categories.all()

    override fun getCategory(id: String): Category? = categories.find(id)

    override fun getCategories(pass: BattlePassApi): List<Category> =
        getCategories().filter { it.pass.id == pass.id }
            .sortedWith(compareBy<Category> { it.display.priority }.thenBy { it.id })

    /** The categories of [pass], by priority then id. */
    fun forPass(pass: BattlePass): List<Category> = getCategories(pass)

    /** The quest with [questId] in a category of [pass]. */
    fun findQuest(pass: BattlePass, questId: String): ActiveQuest? =
        forPass(pass).asSequence().flatMap { it.quests }.firstOrNull { it.id.equals(questId, true) }

    /** The tasks currently picked for every quest in every category. */
    fun activeTasks(): Sequence<ActiveTask> =
        getCategories().asSequence().flatMap { it.quests }.flatMap { it.tasks }
}

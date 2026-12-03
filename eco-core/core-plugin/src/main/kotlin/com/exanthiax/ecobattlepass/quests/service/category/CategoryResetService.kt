package com.exanthiax.ecobattlepass.quests.service.category

import com.exanthiax.ecobattlepass.api.event.CategoryResetEvent
import com.exanthiax.ecobattlepass.core.event.EventDispatcher
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import com.exanthiax.ecobattlepass.quests.service.quest.QuestSelectionService
import com.exanthiax.ecobattlepass.quests.service.task.TaskBindingService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.playerbase.forEachSavedProfile
import wiki.ecohub.data.profile.PlayerProfile
import wiki.ecohub.data.profile.ServerProfile
import java.time.LocalDateTime
import java.util.logging.Level

/** Resets categories on their `reset-time`: new tasks for each quest, and every player's quest progress cleared. */
class CategoryResetService(
    private val plugin: EcoPlugin,
    private val categories: CategoryService,
    private val selection: QuestSelectionService,
    private val bindings: TaskBindingService,
    private val quests: QuestCompletionService,
    private val events: EventDispatcher
) {
    fun resetDue() {
        for (category in categories.getCategories()) {
            if (isDue(category)) {
                reset(category)
            }
        }
    }

    private fun isDue(category: Category): Boolean =
        category.schedule.resetMillis > 0 &&
            category.schedule.elapsedIntervals(LocalDateTime.now()) > ServerProfile.load().read(category.lastResetKey)

    private fun reset(category: Category) {
        ServerProfile.load().write(
            category.lastResetKey,
            category.schedule.elapsedIntervals(LocalDateTime.now()).toInt()
        )

        category.quests.forEach { regenerate(it) }
        events.dispatch(CategoryResetEvent(category))

        forEachSavedProfile(plugin) { uuid ->
            val profile = PlayerProfile.load(uuid)
            category.quests.forEach { quests.reset(profile, it) }
        }.exceptionally { error ->
            plugin.logger.log(Level.WARNING, "Could not reset category ${category.id} for saved players", error)
            null
        }
    }

    private fun regenerate(quest: ActiveQuest) {
        quest.tasks.forEach { it.unbind() }

        quest.tasks = selection.pick(quest).also { selection.save(quest, it) }

        if (quest.category.isActive) {
            quest.tasks.forEach { bindings.bind(it) }
        }
    }
}

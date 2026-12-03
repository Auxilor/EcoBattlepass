package com.exanthiax.ecobattlepass.quests.integration

import com.exanthiax.ecobattlepass.core.placeholders.PlaceholderSource
import com.exanthiax.ecobattlepass.core.time.DurationFormatter
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** `%ecobattlepass_category_*%` for each category. */
class CategoryPlaceholders(
    private val categories: CategoryService,
    private val quests: QuestCompletionService,
    private val durations: DurationFormatter
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        categories.getCategories().flatMap { placeholdersFor(plugin, it) }

    private fun placeholdersFor(plugin: EcoPlugin, category: Category): List<Placeholder> {
        val id = category.id
        val dates = { DateTimeFormatter.ofPattern(plugin.configYml.getString("date-format")) }

        return listOf(
            PlayerPlaceholder(plugin, "category_completed_quests_$id") { player ->
                quests.completedIn(player, category).toString()
            },
            PlayerlessPlaceholder(plugin, "category_quest_amount_$id") { category.quests.size.toString() },
            PlayerlessPlaceholder(plugin, "category_${id}_start_date") { category.schedule.start.format(dates()) },
            PlayerlessPlaceholder(plugin, "category_${id}_start_timer") {
                val millisLeft = millisUntil(category.schedule.start)
                timer(plugin, millisLeft, "category-in-progress")
            },
            PlayerlessPlaceholder(plugin, "category_${id}_end_date") { category.schedule.end?.format(dates()) },
            PlayerlessPlaceholder(plugin, "category_${id}_end_timer") { endTimer(plugin, category) },
            PlayerlessPlaceholder(plugin, "category_${id}_reset_timer") { resetTimer(plugin, category) }
        )
    }

    private fun endTimer(plugin: EcoPlugin, category: Category): String {
        val end = category.schedule.end ?: return plugin.langYml.getFormattedString("infinity")
        val millisLeft = millisUntil(end)

        return timer(plugin, millisLeft, "category-expired")
    }

    private fun timer(plugin: EcoPlugin, millisLeft: Long, doneKey: String): String =
        if (millisLeft <= 0) plugin.langYml.getFormattedString(doneKey) else durations.format(millisLeft)

    private fun resetTimer(plugin: EcoPlugin, category: Category): String {
        if (category.schedule.resetMillis <= 0) {
            return plugin.langYml.getFormattedString("infinity")
        }

        val nextReset = category.schedule.nextReset(LocalDateTime.now())

        return durations.format(nextReset?.let { millisUntil(it).coerceAtLeast(0) } ?: 0)
    }

    private fun millisUntil(time: LocalDateTime): Long =
        time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - System.currentTimeMillis()
}

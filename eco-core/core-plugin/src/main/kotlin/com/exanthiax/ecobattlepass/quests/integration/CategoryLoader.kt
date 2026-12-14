package com.exanthiax.ecobattlepass.quests.integration

import com.exanthiax.ecobattlepass.core.error.LoadContext
import com.exanthiax.ecobattlepass.core.persistence.BattlePassDataKeys
import com.exanthiax.ecobattlepass.core.registry.ConfigLoader
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.quests.model.CategorySchedule
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.category.CategoryDisplay
import com.exanthiax.ecobattlepass.quests.service.category.LockedCategoryDisplay
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.quest.BattleQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestSelectionService
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.core.plugin.EcoPlugin
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class CategoryLoader(
    private val plugin: EcoPlugin,
    private val keys: BattlePassDataKeys,
    private val findPass: (String) -> BattlePass?,
    private val findQuest: (String) -> BattleQuest?,
    private val selection: QuestSelectionService
) : ConfigLoader<Category> {
    override fun load(id: String, config: Config, context: LoadContext): Category? {
        val passId = config.getString("battlepass")
        val pass = findPass(passId)

        if (pass == null) {
            context.violationContext.log(
                ConfigViolation(
                    param = "battlepass",
                    message = "Category $id has an unknown battlepass '$passId', skipping it."
                )
            )
            return null
        }

        val start = LocalDateTime.parse(
            config.getString("start-date"),
            DateTimeFormatter.ofPattern(plugin.configYml.getString("date-format"))
        )
        val duration = config.getInt("duration")
        val name = config.getString("name")
        val item = config.getString("item")
        val lore = config.getStrings("lore")

        return Category(
            id = id,
            pass = pass,
            display = CategoryDisplay(
                name = name,
                title = config.getString("gui-title"),
                item = item,
                lore = lore,
                priority = config.getInt("priority"),
                locked = LockedCategoryDisplay(
                    item = config.getStringOrNull("locked.item") ?: item,
                    name = config.getStringOrNull("locked.name") ?: name,
                    lore = if (config.has("locked.lore")) config.getStrings("locked.lore") else lore
                )
            ),
            schedule = CategorySchedule(
                start = start,
                end = if (duration <= 0) null else start.plusMinutes(duration.toLong()),
                resetMillis = config.getInt("reset-time").toLong() * MILLIS_PER_MINUTE
            ),
            lastResetKey = keys.lastResetInterval(id)
        ) { category ->
            config.getSubsections("quests").mapNotNull { quest(category, it, context) }
        }
    }

    private fun quest(category: Category, config: Config, context: LoadContext): ActiveQuest? {
        val questId = config.getString("id")
        val definition = findQuest(questId)

        if (definition == null) {
            context.violationContext.log(
                ConfigViolation(
                    param = "quests",
                    message = "Category ${category.id} has an unknown quest '$questId', skipping it."
                )
            )
            return null
        }

        return ActiveQuest(
            definition = definition,
            category = category,
            keys = keys.forQuest(questId = definition.id, categoryId = category.id)
        ) { quest, entry ->
            ActiveTask(
                definition = entry.task,
                quest = quest,
                requiredXp = entry.requiredXp,
                keys = keys.forTask(taskId = entry.task.id, questId = definition.id, categoryId = category.id)
            )
        }.apply { tasks = selection.initial(this) }
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}

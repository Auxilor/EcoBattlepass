package com.exanthiax.ecobattlepass.quests.integration

import com.exanthiax.ecobattlepass.core.error.LoadContext
import com.exanthiax.ecobattlepass.core.registry.ConfigLoader
import com.exanthiax.ecobattlepass.passes.model.TierType
import com.exanthiax.ecobattlepass.quests.service.quest.BattleQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestDisplay
import com.exanthiax.ecobattlepass.quests.service.quest.QuestTaskEntry
import com.exanthiax.ecobattlepass.quests.service.task.BattleTask
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation

class QuestLoader(private val findTask: (String) -> BattleTask?) : ConfigLoader<BattleQuest> {
    override fun load(id: String, config: Config, context: LoadContext): BattleQuest? {
        val tier = TierType.entries.firstOrNull { it.name.equals(config.getString("battlepass-tier"), true) }

        if (tier == null) {
            context.violationContext.log(
                ConfigViolation(
                    param = "battlepass-tier",
                    message = "Quest $id must have a battlepass-tier of free or premium, skipping it."
                )
            )
            return null
        }

        return BattleQuest(
            id = id,
            tier = tier,
            display = QuestDisplay(
                item = config.getString("display.item"),
                name = config.displayName(),
                description = config.getStrings("display.description")
            ),
            points = config.getInt("battlepass-points"),
            taskAmount = config.getInt("task-amount"),
            entries = config.getSubsections("tasks").mapNotNull { entry(id, it, context) }
        )
    }

    private fun entry(id: String, config: Config, context: LoadContext): QuestTaskEntry? {
        val taskId = config.getString("id")
        val task = findTask(taskId)

        if (task == null) {
            context.violationContext.log(ConfigViolation(
                param = "tasks",
                message = "Quest $id has an unknown task '$taskId', skipping it."
            ))
            return null
        }

        return QuestTaskEntry(task, config.getDoubleFromExpression("xp"))
    }
}

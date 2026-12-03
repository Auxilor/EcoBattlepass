package com.exanthiax.ecobattlepass.display

import com.exanthiax.ecobattlepass.core.text.replaceEach
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.formatWithCommas
import wiki.ecohub.ui.text.formatEco

/** Fills task placeholders such as `%task%` and `%current_task_xp%` into text. */
class TaskText(
    private val plugin: EcoPlugin,
    private val tasks: TaskProgressService
) {
    fun render(input: String, task: ActiveTask, player: Player): String {
        val progress = tasks.progress(player, task)

        return input
            .replaceEach(
                "%task%" to task.definition.name,
                "%task_id%" to task.id,
                "%current_task_xp%" to progress.toNiceString(),
                "%current_task_xp_formatted%" to progress.formatWithCommas(),
                "%required_task_xp%" to task.requiredXp.toNiceString(),
                "%required_task_xp_formatted%" to task.requiredXp.formatWithCommas()
            )
            .formatEco(player = player, formatPlaceholders = true)
    }

    /** The task's lines in a quest icon, from `quests-icon.tasks-format` in config.yml. */
    fun iconDescription(task: ActiveTask, player: Player): List<String> =
        plugin.configYml.getStrings("quests-icon.tasks-format").flatMap { line ->
            when {
                line.contains("%task%", ignoreCase = true) -> listOf(render(line, task, player))
                line.contains("%task_lore%", ignoreCase = true) -> task.definition.lore.map { loreLine ->
                    render(line.replace(oldValue = "%task_lore%", newValue = loreLine), task, player)
                }

                else -> listOf(line)
            }
        }.formatEco(player, true)
}

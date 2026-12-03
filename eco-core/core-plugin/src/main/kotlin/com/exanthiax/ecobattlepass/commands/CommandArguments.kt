package com.exanthiax.ecobattlepass.commands

import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandContext

internal val commonAmounts = listOf("1", "10", "100", "1000")

private const val CATEGORY_INDEX = 2
private const val QUEST_INDEX = 3
private const val TASK_INDEX = 4

/** The ids of a `<category> <quest> <task>` argument triple. */
internal data class TaskIds(val category: String, val quest: String, val task: String)

/** The players named by argument [index]: one online player, or every online player for `all`. */
internal fun CommandContext<*>.players(index: Int): List<Player> {
    val name = argument(index, "player-required")

    return if (name.equals("all", ignoreCase = true)) {
        Bukkit.getOnlinePlayers().toList()
    } else {
        listOf(Bukkit.getPlayer(name) ?: fail("player-not-found"))
    }
}

internal fun CommandContext<*>.battlePass(index: Int, services: CommandServices): BattlePass =
    services.passes.getPass(argument(index, "pass-required")) ?: fail("pass-not-found")

/** The ids of `<category> <quest> <task>` from argument 2, each required. */
internal fun CommandContext<*>.taskIds(): TaskIds = TaskIds(
    category = argument(CATEGORY_INDEX, "category-required"),
    quest = argument(QUEST_INDEX, "quest-required"),
    task = argument(TASK_INDEX, "task-required")
)

/** The active task named by [ids], in a category of [pass]. */
internal fun CommandContext<*>.task(services: CommandServices, pass: BattlePass, ids: TaskIds): ActiveTask {
    val category = services.categories.getCategory(ids.category)?.takeIf { it.pass == pass } ?: fail("invalid-category")
    val quest = category.quests.find { it.id.equals(ids.quest, true) } ?: fail("invalid-quest")
    return quest.tasks.find { it.id.equals(ids.task, true) } ?: fail("invalid-task")
}

internal fun playerNamesAndAll(): List<String> = Bukkit.getOnlinePlayers().map { it.name } + "all"

internal fun passIds(services: CommandServices): List<String> = services.passes.getPasses().map { it.id }

/** Completions for `<player|all> <pass> <category> <quest> <task>`. */
internal fun CommandContext<*>.taskCompletions(services: CommandServices): List<String> = when (args.size) {
    1 -> playerNamesAndAll()
    2 -> passIds(services)
    CATEGORY_INDEX + 1 -> services.categories.getCategories().map { it.id }
    QUEST_INDEX + 1 -> namedQuests(services).map { it.id }
    TASK_INDEX + 1 -> namedQuests(services)
        .find { it.id.equals(args[QUEST_INDEX], true) }
        ?.tasks
        .orEmpty()
        .map { it.id }

    else -> emptyList()
}

private fun CommandContext<*>.namedQuests(services: CommandServices): List<ActiveQuest> =
    services.categories.getCategory(args[CATEGORY_INDEX])?.quests.orEmpty()

/** The name shown for [players]: theirs, or `all players`. */
internal fun displayName(players: List<Player>): String =
    if (players.size > 1) "all players" else players.first().name

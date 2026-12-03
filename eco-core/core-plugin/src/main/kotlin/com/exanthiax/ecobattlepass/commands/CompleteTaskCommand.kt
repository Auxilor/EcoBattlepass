package com.exanthiax.ecobattlepass.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

internal fun CommandBuilder<CommandSender>.completeTaskCommand(
    services: CommandServices,
    messages: CommandMessages
) = subcommand(name = "complete_task", permission = "ecobattlepass.command.completetask") {
    executes {
        if (args.isEmpty()) {
            reject(messages::sendCompleteTaskUsage)
        }

        val players = players(0)
        val pass = battlePass(1, services)
        val task = task(services, pass, taskIds())
        val toComplete = players.filterNot { services.tasks.isCompleted(it, task) }

        for (player in toComplete) {
            player.runOwned(plugin) { services.tasks.complete(player, task) }
        }

        val key = if (toComplete.isEmpty()) "task-already-completed" else "completed-task"

        sender.sendMessage(
            messages.format(messages.message(key), players.first(), 1, pass, task)
                .replace(oldValue = "%playername%", newValue = displayName(players))
        )
    }

    completes {
        taskCompletions(services)
    }
}

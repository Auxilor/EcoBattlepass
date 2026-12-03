package com.exanthiax.ecobattlepass.commands.reset

import com.exanthiax.ecobattlepass.commands.CommandMessages
import com.exanthiax.ecobattlepass.commands.CommandServices
import com.exanthiax.ecobattlepass.commands.battlePass
import com.exanthiax.ecobattlepass.commands.displayName
import com.exanthiax.ecobattlepass.commands.passIds
import com.exanthiax.ecobattlepass.commands.playerNamesAndAll
import com.exanthiax.ecobattlepass.commands.players
import com.exanthiax.ecobattlepass.commands.task
import com.exanthiax.ecobattlepass.commands.taskCompletions
import com.exanthiax.ecobattlepass.commands.taskIds
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.resetBattlepassCommand(
    services: CommandServices,
    messages: CommandMessages
) = subcommand(name = "battlepass", permission = "ecobattlepass.command.reset.battlepass") {
    executes {
        val players = players(0)
        val pass = battlePass(1, services)

        for (player in players) {
            services.resets.reset(player, pass)
        }

        sender.sendMessage(
            messages.format(messages.message("reset-player"), players.first(), 0, pass)
                .replace(oldValue = "%playername%", newValue = displayName(players))
        )
    }

    completes {
        when (args.size) {
            1 -> playerNamesAndAll()
            2 -> passIds(services)
            else -> emptyList()
        }
    }
}

internal fun CommandBuilder<CommandSender>.resetTaskCommand(
    services: CommandServices,
    messages: CommandMessages
) = subcommand(name = "task", permission = "ecobattlepass.command.reset.task") {
    executes {
        val players = players(0)
        val pass = battlePass(1, services)
        val task = task(services, pass, taskIds())

        for (player in players) {
            services.tasks.reset(player, task)
        }

        sender.sendMessage(
            messages.format(messages.message("reset-task"), players.first(), 0, pass, task)
                .replace(oldValue = "%playername%", newValue = displayName(players))
        )
    }

    completes {
        taskCompletions(services)
    }
}

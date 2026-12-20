package wiki.ecohub.ecobattlepass.commands.reset

import wiki.ecohub.ecobattlepass.commands.CommandMessages
import wiki.ecohub.ecobattlepass.commands.CommandServices
import wiki.ecohub.ecobattlepass.commands.battlePass
import wiki.ecohub.ecobattlepass.commands.displayName
import wiki.ecohub.ecobattlepass.commands.passIds
import wiki.ecohub.ecobattlepass.commands.playerNamesAndAll
import wiki.ecohub.ecobattlepass.commands.players
import wiki.ecohub.ecobattlepass.commands.task
import wiki.ecohub.ecobattlepass.commands.taskCompletions
import wiki.ecohub.ecobattlepass.commands.taskIds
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

package wiki.ecohub.ecobattlepass.commands.give

import wiki.ecohub.ecobattlepass.commands.CommandMessages
import wiki.ecohub.ecobattlepass.commands.CommandServices
import wiki.ecohub.ecobattlepass.commands.battlePass
import wiki.ecohub.ecobattlepass.commands.commonAmounts
import wiki.ecohub.ecobattlepass.commands.players
import wiki.ecohub.ecobattlepass.commands.task
import wiki.ecohub.ecobattlepass.commands.taskCompletions
import wiki.ecohub.ecobattlepass.commands.taskIds
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val AMOUNT_INDEX = 5

internal fun CommandBuilder<CommandSender>.giveTaskXPCommand(
    services: CommandServices,
    messages: CommandMessages
) = subcommand(name = "taskxp", permission = "ecobattlepass.command.give.taskxp") {
    executes {
        val players = players(0)
        val pass = battlePass(1, services)
        val ids = taskIds()
        val amountArg = argument(AMOUNT_INDEX, "amount-required")
        val task = task(services, pass, ids)
        val amount = amountArg.toDoubleOrNull() ?: fail("invalid-amount")

        for (player in players) {
            player.runOwned(plugin) {
                services.tasks.giveXp(player, task, amount)

                val given = messages.message("given-task-progress")
                val received = messages.message("received-task-progress")

                sender.sendMessage(messages.format(given, player, amount, pass, task))
                player.sendMessage(messages.format(received, player, amount, pass, task))
            }
        }
    }

    completes {
        if (args.size == AMOUNT_INDEX + 1) commonAmounts else taskCompletions(services)
    }
}

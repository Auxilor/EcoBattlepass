package wiki.ecohub.ecobattlepass.commands

import wiki.ecohub.ecobattlepass.commands.give.giveTaskXPCommand
import wiki.ecohub.ecobattlepass.commands.give.giveTiersCommand
import wiki.ecohub.ecobattlepass.commands.give.giveXPCommand
import wiki.ecohub.ecobattlepass.commands.reset.resetBattlepassCommand
import wiki.ecohub.ecobattlepass.commands.reset.resetTaskCommand
import wiki.ecohub.ecobattlepass.display.MenuNavigation
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

/** `/ecobattlepass` and its subcommands. */
fun EcoPlugin.ecoBattlePassCommand(
    services: CommandServices,
    messages: CommandMessages,
    navigation: MenuNavigation
): EcoCommand = command(name = "ecobattlepass", permission = "ecobattlepass.command.ecobattlepass") {
    questsCommand(services, messages, navigation)
    reloadSubcommand("ecobattlepass.command.reload", "count" to { services.passes.getPasses().size })
    completeTaskCommand(services, messages)

    subcommand(name = "reset", permission = "ecobattlepass.command.reset") {
        resetBattlepassCommand(services, messages)
        resetTaskCommand(services, messages)

        executes { messages.sendResetUsage(sender) }
    }

    subcommand(name = "give", permission = "ecobattlepass.command.give") {
        giveXPCommand(services, messages)
        giveTiersCommand(services, messages)
        giveTaskXPCommand(services, messages)

        executes { messages.sendGiveUsage(sender) }
    }

    tiersCommand(services, messages, navigation)
    setPremiumCommand(services, messages)
}

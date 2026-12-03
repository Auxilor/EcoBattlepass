package com.exanthiax.ecobattlepass.commands

import com.exanthiax.ecobattlepass.display.MenuNavigation
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** An unknown pass sends `pass-not-found` and then the usage. */
internal fun CommandBuilder<CommandSender>.tiersCommand(
    services: CommandServices,
    messages: CommandMessages,
    navigation: MenuNavigation
) = playerSubcommand(name = "tiers", permission = "ecobattlepass.command.tier") {
    executes {
        val passId = args.firstOrNull() ?: reject(messages::sendTiersUsage)
        val pass = services.passes.getPass(passId) ?: reject { target ->
            target.sendMessage(messages.message("pass-not-found"))
            messages.sendTiersUsage(target)
        }

        navigation.openTiers(sender, pass, false)
    }

    completes {
        if (args.size == 1) passIds(services) else emptyList()
    }
}

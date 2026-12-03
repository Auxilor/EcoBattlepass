package com.exanthiax.ecobattlepass.commands

import com.exanthiax.ecobattlepass.display.MenuNavigation
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.questsCommand(
    services: CommandServices,
    messages: CommandMessages,
    navigation: MenuNavigation
) = playerSubcommand(name = "quests", permission = "ecobattlepass.command.quests") {
    executes {
        if (args.isEmpty()) {
            reject(messages::sendQuestsUsage)
        }

        val pass = battlePass(0, services)
        val categoryId = args.getOrNull(1)

        if (categoryId == null) {
            navigation.openCategories(sender, pass, false)
        } else {
            val category = services.categories.forPass(pass).firstOrNull { it.id.equals(categoryId, ignoreCase = true) }
                ?: fail("invalid-category")

            navigation.openQuests(sender, category, false)
        }
    }

    completes {
        when (args.size) {
            1 -> passIds(services)
            2 -> services.passes.getPass(args[0])
                ?.let { pass -> services.categories.forPass(pass).map { it.id } }
                .orEmpty()
            else -> emptyList()
        }
    }
}

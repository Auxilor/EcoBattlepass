package com.exanthiax.ecobattlepass.commands.give

import com.exanthiax.ecobattlepass.commands.CommandMessages
import com.exanthiax.ecobattlepass.commands.CommandServices
import com.exanthiax.ecobattlepass.commands.battlePass
import com.exanthiax.ecobattlepass.commands.commonAmounts
import com.exanthiax.ecobattlepass.commands.displayName
import com.exanthiax.ecobattlepass.commands.passIds
import com.exanthiax.ecobattlepass.commands.playerNamesAndAll
import com.exanthiax.ecobattlepass.commands.players
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.runOwned

private const val AMOUNT_ARGS = 3

/** What one `give` amount subcommand parses, gives, and says. */
private class AmountGift(
    val name: String,
    val parse: (String) -> Number?,
    val givenKey: String,
    val receivedKey: String,
    val give: (Player, BattlePass, Number) -> Unit
)

/**
 * `give xp <player|all> <pass> <amount>`. A single player's sender message waits for their region;
 * for `all` it is sent once.
 */
internal fun CommandBuilder<CommandSender>.giveXPCommand(services: CommandServices, messages: CommandMessages) =
    giveAmountCommand(
        AmountGift(
            name = "xp",
            parse = { it.toDoubleOrNull() },
            givenKey = "given-experience",
            receivedKey = "received-experience"
        ) { player, pass, amount ->
            services.progression.giveExactXp(player, pass, amount.toDouble())
        },
        services,
        messages
    )

/** `give tiers <player|all> <pass> <amount>`, sent as [giveXPCommand] sends. */
internal fun CommandBuilder<CommandSender>.giveTiersCommand(services: CommandServices, messages: CommandMessages) =
    giveAmountCommand(
        AmountGift(
            name = "tiers",
            parse = { it.toIntOrNull() },
            givenKey = "given-tiers",
            receivedKey = "received-tiers"
        ) { player, pass, amount ->
            services.progression.giveExactTiers(player, pass, amount.toInt())
        },
        services,
        messages
    )

private fun CommandBuilder<CommandSender>.giveAmountCommand(
    gift: AmountGift,
    services: CommandServices,
    messages: CommandMessages
) = subcommand(name = gift.name, permission = "ecobattlepass.command.give.${gift.name}") {
    executes {
        val players = players(0)
        val pass = battlePass(1, services)
        val amount = argument(
            index = 2,
            missingKey = "amount-required",
            invalidKey = "invalid-amount",
            parse = gift.parse
        )
        val isAll = players.size > 1

        for (player in players) {
            player.runOwned(plugin) {
                gift.give(player, pass, amount)
                player.sendMessage(messages.format(messages.message(gift.receivedKey), player, amount, pass))

                if (!isAll) {
                    sendGiven(messages, messages.message(gift.givenKey), players, pass, amount)
                }
            }
        }

        if (isAll) {
            sendGiven(messages, messages.message(gift.givenKey), players, pass, amount)
        }
    }

    completes {
        when (args.size) {
            1 -> playerNamesAndAll()
            2 -> passIds(services)
            AMOUNT_ARGS -> commonAmounts
            else -> emptyList()
        }
    }
}

private fun CommandContext<CommandSender>.sendGiven(
    messages: CommandMessages,
    message: String,
    players: List<Player>,
    pass: BattlePass,
    amount: Number
) {
    sender.sendMessage(
        messages.format(message, players.first(), amount, pass)
            .replace(oldValue = "%playername%", newValue = displayName(players))
    )
}

package com.exanthiax.ecobattlepass.commands

import com.exanthiax.ecobattlepass.passes.service.BattlePass
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.ui.text.formatEco

private val enableArgs = setOf("silent", "true", "yes", "1")
private val disableArgs = setOf("false", "no", "0")
private val booleanCompletions = listOf("true", "false")
private val silentCompletions = listOf("silent")

private const val SILENT_ARGS = 4

/** `setpremium <player> <pass> [true|false] [silent]`; `silent` alone means true, without the broadcast. */
internal fun CommandBuilder<CommandSender>.setPremiumCommand(
    services: CommandServices,
    messages: CommandMessages
) = subcommand(name = "setpremium", permission = "ecobattlepass.command.setpremium") {
    executes {
        if (args.isEmpty()) {
            reject(messages::sendSetPremiumUsage)
        }

        val player = players(0).singleOrNull() ?: fail("player-required")
        val pass = battlePass(1, services)
        val state = args.getOrNull(2)?.lowercase()

        val setToPremium = when {
            state == null || state in enableArgs -> true
            state in disableArgs -> false
            else -> reject(messages::sendSetPremiumUsage)
        }

        val silent = state == "silent" || args.getOrNull(SILENT_ARGS - 1)?.lowercase() == "silent"

        player.runOwned(plugin) { applyPremium(PremiumChange(player, pass, setToPremium, silent), services, messages) }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> passIds(services)
            SILENT_ARGS - 1 -> booleanCompletions
            SILENT_ARGS -> silentCompletions
            else -> emptyList()
        }
    }
}

private class PremiumChange(val player: Player, val pass: BattlePass, val premium: Boolean, val silent: Boolean)

@Suppress("DEPRECATION")
private fun CommandContext<CommandSender>.applyPremium(
    change: PremiumChange,
    services: CommandServices,
    messages: CommandMessages
) {
    val player = change.player
    val format = { key: String -> messages.format(messages.message(key), player, 0, change.pass) }

    if (change.premium == services.premium.hasPremium(player, change.pass)) {
        sender.sendMessage(format(if (change.premium) "already-premium" else "not-premium"))
        return
    }

    services.premium.setPremium(player, change.pass, change.premium)

    if (change.premium) {
        PlayableSound.create(plugin.configYml.getSubsection("sound.premium-unlocked"))?.playTo(player)
    }

    sender.sendMessage(format(if (change.premium) "premium-given" else "premium-removed"))
    player.sendMessage(format(if (change.premium) "premium-unlocked" else "premium-revoked"))

    if (change.premium && !change.silent) {
        Bukkit.broadcastMessage(format("premium-broadcast").formatEco(player))
    }
}

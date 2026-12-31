package wiki.ecohub.ecobattlepass.commands

import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.platform.registerPermission
import wiki.ecohub.ecobattlepass.display.MenuNavigation
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimOutcome
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimRequestService
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimResult
import wiki.ecohub.ecobattlepass.passes.ui.TierItemCache
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.openMenu
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault

private val actions = listOf("tiers", "quests", "claim")
private val claimTypes = listOf("free", "premium")

private const val CLAIM_TYPE_ARGS = 3

/** Each pass's own command: the pass menu, `tiers`, `quests <category>` and `claim <tier|all> [type]`. */
class PassCommands(
    private val plugin: EcoPlugin,
    private val services: CommandServices,
    private val claims: ClaimRequestService,
    private val cache: TierItemCache,
    private val messages: CommandMessages,
    private val navigation: MenuNavigation
) {
    private var commands = emptyList<EcoCommand>()

    /** Replaces the registered pass commands with those of [passes]. */
    fun update(passes: Collection<BattlePass>) {
        commands.forEach { it.unregister() }
        commands = passes.map { command(it) }
        commands.forEach { it.register() }
    }

    private fun command(pass: BattlePass): EcoCommand {
        val name = pass.access.command
        val permission = "ecobattlepass.command.$name"

        allowByDefault(permission, name)

        return plugin.playerCommand(name = name, permission = permission) {
            executes { run(pass) }
            completes { completions(pass) }
        }
    }

    private fun allowByDefault(permission: String, name: String) {
        val permissions = Bukkit.getPluginManager()

        if (permissions.getPermission(permission) == null) {
            permissions.registerPermission(
                permission = Permission(permission, "Allows the use of /$name", PermissionDefault.TRUE),
                parent = permissions.getPermission("ecobattlepass.command.*")
            )
        }
    }

    private fun CommandContext<Player>.run(pass: BattlePass) {
        when (args.getOrNull(0)?.lowercase()) {
            null -> navigation.openPass(sender, pass)
            "tiers" -> navigation.openTiers(sender, pass, false)
            "quests" -> openQuests(pass)
            "claim" -> claim(pass)
            else -> reject(messages::sendPassUsage)
        }
    }

    private fun CommandContext<Player>.openQuests(pass: BattlePass) {
        val categoryId = argument(1, "category-required")
        val category = services.categories.forPass(pass).firstOrNull { it.id.equals(categoryId, ignoreCase = true) }
            ?: fail("invalid-category")

        navigation.openQuests(sender, category, false)
    }

    private fun CommandContext<Player>.claim(pass: BattlePass) {
        val tierArg = args.getOrNull(1)?.lowercase() ?: reject(messages::sendPassUsage)
        val track = args.getOrNull(2)?.lowercase()

        if (tierArg == "all") {
            report(claims.claimAll(sender, pass, track), 0, true)
        } else {
            val tierNumber = tierArg.toIntOrNull() ?: reject(messages::sendPassUsage)
            report(claims.claim(sender, pass, tierNumber, track), tierNumber, false)
        }
    }

    private fun CommandContext<Player>.report(result: ClaimResult, tierNumber: Int, all: Boolean) {
        when (result.outcome) {
            ClaimOutcome.CLAIMED -> claimed(result.claimed, all)
            ClaimOutcome.TIER_NOT_FOUND -> messages.sendCounted(
                sender = sender,
                key = "tier-not-found",
                placeholder = "tier",
                value = tierNumber
            )
            ClaimOutcome.NOT_UNLOCKED -> messages.sendCounted(
                sender = sender,
                key = "tier-not-unlocked",
                placeholder = "tier",
                value = tierNumber
            )
            ClaimOutcome.ALREADY_CLAIMED -> messages.sendCounted(
                sender = sender,
                key = "tier-already-claimed",
                placeholder = "tier",
                value = tierNumber
            )
            ClaimOutcome.NO_PREMIUM -> sender.sendMessage(messages.message("claim-no-premium"))
            ClaimOutcome.NOTHING_TO_CLAIM -> sender.sendMessage(messages.message("no-rewards-to-claim"))
            ClaimOutcome.INVALID_TRACK -> messages.sendPassUsage(sender)
        }
    }

    private fun CommandContext<Player>.claimed(count: Int, all: Boolean) {
        cache.invalidateAll()
        sender.openMenu?.refresh(sender)

        if (all) {
            messages.sendCounted(sender = sender, key = "claim-all-success", placeholder = "count", value = count)
        }
    }

    private fun CommandContext<Player>.completions(pass: BattlePass): List<String> {
        val action = args.firstOrNull()?.lowercase()

        return when {
            args.size == 1 -> actions
            args.size == 2 && action == "quests" -> services.categories.forPass(pass).map { it.id }
            args.size == 2 && action == "claim" -> pass.tiers.map { it.number.toString() } + "all"
            args.size == CLAIM_TYPE_ARGS && action == "claim" -> claimTypes
            else -> emptyList()
        }
    }
}

package com.exanthiax.ecobattlepass.passes.integration

import com.exanthiax.ecobattlepass.core.placeholders.PlaceholderSource
import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.passes.ui.TierLore
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.formatWithCommas
import wiki.ecohub.math.toNumeral
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerDynamicPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import wiki.ecohub.ui.text.formatEco
import java.util.regex.Pattern

/** `%ecobattlepass_*%` for each battle pass: tiers, XP, claims and tier reward lines. */
class BattlePassPlaceholders(
    private val passes: BattlePassService,
    private val store: PassProgressStore,
    private val claims: ClaimService,
    private val text: PassText,
    private val lore: TierLore
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        passes.getPasses().flatMap { pass -> passPlaceholders(plugin, pass) + rewardPlaceholders(plugin, pass) }

    private fun passPlaceholders(plugin: EcoPlugin, pass: BattlePass): List<Placeholder> {
        val id = pass.id

        return listOf(
            PlayerlessPlaceholder(plugin, "${id}_name") { pass.name },
            PlayerPlaceholder(plugin, "has_unclaimed_rewards_$id") { player ->
                plugin.langYml.getString(if (claims.claimable(player, pass) > 0) "yes" else "no")
                    .formatEco(player = player, formatPlaceholders = true)
            },
            PlayerlessPlaceholder(plugin, "${id}_max_tiers") { pass.maxTier.toString() },
            PlayerlessPlaceholder(plugin, "${id}_max_tiers_numeral") { pass.maxTier.toNumeral() },
            PlayerDynamicPlaceholder(plugin, Pattern.compile("tier_state_${id}_\\d+$")) { key, player ->
                val tierToken = key.split("_").last()
                tierToken.toIntOrNull()?.let { claims.state(player, pass, it).toString() } ?: "Invalid tier $tierToken"
            },
            PlayerPlaceholder(plugin, "${id}_pass_type") { player -> text.passType(pass, player) },
            PlayerPlaceholder(plugin, "tier_$id") { player -> store.tier(player, pass).toNiceString() },
            PlayerPlaceholder(plugin, "tier_${id}_numeral") { player -> store.tier(player, pass).toNumeral() },
            PlayerPlaceholder(plugin, "xp_required_$id") { player -> text.requiredXp(pass, player) },
            PlayerPlaceholder(
                plugin,
                "xp_required_${id}_formatted"
            ) { player -> text.requiredXpForDisplay(pass, player) },
            PlayerPlaceholder(plugin, "xp_$id") { player -> store.currentXp(player, pass).toNiceString() },
            PlayerPlaceholder(plugin, "xp_${id}_formatted") { player ->
                store.currentXp(player, pass).formatWithCommas()
            },
            PlayerPlaceholder(plugin, "claimable_$id") { player -> claims.claimable(player, pass).toNiceString() },
            PlayerPlaceholder(plugin, "${id}_percentage_progress") { player -> text.progress(pass, player) }
        )
    }

    private fun rewardPlaceholders(plugin: EcoPlugin, pass: BattlePass): List<Placeholder> =
        REWARD_LINES.map { (name, placeholder) ->
            PlayerDynamicPlaceholder(
                plugin,
                Pattern.compile("tier_${name}_reward_${pass.id}_\\d+_\\d+$")
            ) { key, player ->
                rewardLine(pass, key, placeholder, player)
            }
        }

    private fun rewardLine(pass: BattlePass, key: String, placeholder: String, player: Player): String {
        val parts = key.split("_")
        val lineIndex = parts.last().toIntOrNull()
        val tier = parts[parts.size - 2].toIntOrNull()?.let { pass.getTier(it) }

        return when {
            lineIndex == null -> ""
            tier == null -> "Invalid tier"
            else -> lore.format(listOf(placeholder), pass, tier, player).getOrElse(lineIndex) { "" }
        }
    }

    private companion object {
        val REWARD_LINES = listOf(
            "free" to "%free-rewards%",
            "premium" to "%premium-rewards%",
            "claimed_free" to "%claimed-free-rewards%",
            "claimed_premium" to "%claimed-premium-rewards%"
        )
    }
}

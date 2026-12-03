package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.passes.model.TierType
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.rewards.ui.displayNameFor
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.formatEco

/**
 * Tier text with its reward lists: `%free-rewards%`, `%premium-rewards%` and their `claimed`
 * forms expand to one line per reward, and every other line gets the tier's placeholders.
 */
class TierLore(
    private val plugin: EcoPlugin,
    private val premium: PremiumService,
    private val text: PassText
) {
    /** Lines for [tier]; [only] blanks the reward lists of the other track. */
    fun format(
        lines: List<String>,
        pass: BattlePass,
        tier: BattlePassTier,
        player: Player,
        only: TierType? = null
    ): List<String> {
        val result = lines.flatMap { line ->
            val list = REWARD_LISTS.firstOrNull { line.contains(it.placeholder) }

            when {
                list == null -> listOf(text.render(line, tier, pass, player))
                only != null && only != list.type -> listOf(line.replace(oldValue = list.placeholder, newValue = ""))
                else -> rewardLines(line, list, pass, tier, player)
            }
        }

        return result.formatEco(player, true)
    }

    private fun rewardLines(
        line: String,
        list: RewardList,
        pass: BattlePass,
        tier: BattlePassTier,
        player: Player
    ): List<String> {
        val rewards = rewardsFormatted(tier, list.type, player)
        val empty = plugin.configYml.getFormattedString("tiers-gui.buttons.empty-rewards-format")

        if (rewards.isEmpty()) {
            return listOf(line.replace(oldValue = list.placeholder, newValue = empty))
        }

        val format = list.formatPath(premium.hasPremium(player, pass))
            ?.let { plugin.configYml.getFormattedString(it) }
            ?: empty

        return rewards.map { reward ->
            val value = if (reward.startsWith("&") || reward.startsWith("§")) {
                reward
            } else {
                format.replace(oldValue = "%reward%", newValue = reward)
            }

            line.replace(oldValue = list.placeholder, newValue = value)
        }
    }

    private fun rewardsFormatted(tier: BattlePassTier, type: TierType, player: Player): List<String> {
        val format = plugin.configYml.getFormattedString("tiers-gui.buttons.${type.name.lowercase()}-rewards-format")

        return tier.rewards.filter { it.type == type }.flatMap { reward ->
            val lore = reward.reward.lore.map { format.replace(oldValue = "%reward%", newValue = it) }

            listOf(reward.reward.displayNameFor(player)) + lore
        }.formatEco(player, true)
    }

    private class RewardList(
        val placeholder: String,
        val type: TierType,
        val formatPath: (hasPremium: Boolean) -> String?
    )

    private companion object {
        const val BUTTONS = "tiers-gui.buttons"

        val REWARD_LISTS = listOf(
            RewardList("%free-rewards%", TierType.FREE) { "$BUTTONS.free-rewards-format" },
            RewardList("%premium-rewards%", TierType.PREMIUM) { hasPremium ->
                if (hasPremium) "$BUTTONS.premium-rewards-format" else "$BUTTONS.missing-premium-rewards-format"
            },
            RewardList("%claimed-free-rewards%", TierType.FREE) { "$BUTTONS.claimed-free-rewards-format" },
            RewardList("%claimed-premium-rewards%", TierType.PREMIUM) { "$BUTTONS.claimed-premium-rewards-format" }
        )
    }
}

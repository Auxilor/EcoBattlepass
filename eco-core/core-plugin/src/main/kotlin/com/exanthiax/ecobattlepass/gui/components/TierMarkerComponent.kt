package com.exanthiax.ecobattlepass.gui.components

import com.exanthiax.ecobattlepass.api.getTier
import com.exanthiax.ecobattlepass.battlepass.BattlePass
import com.exanthiax.ecobattlepass.tiers.BPTier
import com.exanthiax.ecobattlepass.utils.InternalPlaceholders
import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.gui.component.LevelComponent
import com.willfp.eco.core.gui.component.LevelState
import com.willfp.eco.core.gui.menu.Menu
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.builder.ItemStackBuilder
import com.willfp.eco.core.placeholder.context.placeholderContext
import com.willfp.eco.util.NumberUtils.evaluateExpression
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import kotlin.math.floor

/**
 * Shows the player's progress through the tiers of [pass] in split layout, one marker per tier.
 *
 * Each marker shows `tiers-gui.buttons.marker.<state>`, where the state is `unlocked`,
 * `in-progress` or `locked`, with the amount from `tiers-gui.buttons.marker.item-amount`.
 * The marker does not show rewards and does nothing when clicked.
 */
class TierMarkerComponent(
    private val plugin: EcoPlugin,
    private val pass: BattlePass,
    override val pattern: List<String>,
    private val maxItemAmount: Int
) : LevelComponent() {
    override val maxLevel = pass.maxLevel
    override val updatesLive = true

    override fun getLevelItem(player: Player, menu: Menu, level: Int, levelState: LevelState): ItemStack {
        val path = "tiers-gui.buttons.marker.${levelState.key}"
        val tier = pass.getTier(level) ?: BPTier(level, pass)
        val item = InternalPlaceholders.TierPlaceholders.replace(
            plugin.configYml.getString("$path.item"),
            tier,
            pass,
            player
        )
        val amount = floor(
            evaluateExpression(
                plugin.configYml.getString("tiers-gui.buttons.marker.item-amount")
                    .replace(oldValue = "%level%", newValue = level.toString()),
                placeholderContext(player = player)
            )
        ).toInt().coerceIn(minimumValue = 1, maximumValue = maxItemAmount)

        return ItemStackBuilder(Items.lookup(item))
            .setDisplayName(tier.format(plugin.configYml.getString("$path.name"), player, null).firstOrNull().orEmpty())
            .addLoreLines(tier.format(plugin.configYml.getStrings("$path.lore"), player, null))
            .setAmount(amount)
            .build()
    }

    override fun getLevelState(player: Player, level: Int): LevelState {
        val current = player.getTier(pass)
        return when {
            level <= current -> LevelState.UNLOCKED
            level == current + 1 -> LevelState.IN_PROGRESS
            else -> LevelState.LOCKED
        }
    }

    companion object {
        /** The marker pattern, or null when it is missing or has no marker slots. */
        fun patternOrNull(plugin: EcoPlugin): List<String>? =
            plugin.configYml.getStrings("tiers-gui.layouts.split.marker-pattern")
                .takeIf { rows -> rows.any { row -> row.any { it != '0' } } }
    }
}

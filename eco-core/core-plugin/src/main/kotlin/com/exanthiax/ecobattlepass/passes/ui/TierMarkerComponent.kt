package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.menus.component.LevelComponent
import wiki.ecohub.modules.menus.component.LevelState
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.ui.placeholder.placeholderContext
import kotlin.math.floor

/**
 * Shows the player's progress through the tiers of [pass] in split layout, one marker per tier.
 *
 * Each marker shows `tiers-gui.buttons.marker.<state>`, where the state is `unlocked`,
 * `in-progress` or `locked`, with the amount from `tiers-gui.buttons.marker.item-amount`.
 * The marker does not show rewards and does nothing when clicked.
 */
class TierMarkerComponent(
    private val context: TierMenuContext,
    private val pass: BattlePass,
    override val pattern: List<String>,
    private val maxItemAmount: Int
) : LevelComponent() {
    override val maxLevel = pass.maxTier

    override val updatesLive = true

    override fun getLevelItem(player: Player, menu: Menu, level: Int, levelState: LevelState): ItemStack {
        val config = context.plugin.configYml
        val path = "tiers-gui.buttons.marker.${levelState.key}"
        val tier = pass.getTier(level) ?: BattlePassTier.empty(level)
        val amount = floor(
            evaluateExpression(
                config.getString("tiers-gui.buttons.marker.item-amount")
                    .replace(oldValue = "%level%", newValue = level.toString()),
                placeholderContext(player = player)
            )
        ).toInt().coerceIn(minimumValue = 1, maximumValue = maxItemAmount)

        return ItemStackBuilder(Items.lookup(context.text.render(config.getString("$path.item"), tier, pass, player)))
            .setDisplayName(
                context.lore.format(listOf(config.getString("$path.name")), pass, tier, player).firstOrNull().orEmpty()
            )
            .addLoreLines(context.lore.format(config.getStrings("$path.lore"), pass, tier, player))
            .setAmount(amount)
            .build()
    }

    override fun getLevelState(player: Player, level: Int): LevelState {
        val current = context.store.tier(player, pass)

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

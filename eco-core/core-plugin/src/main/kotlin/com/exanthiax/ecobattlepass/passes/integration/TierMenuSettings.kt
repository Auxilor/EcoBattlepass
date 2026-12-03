package com.exanthiax.ecobattlepass.passes.integration

import com.exanthiax.ecobattlepass.passes.model.EmptyDisplayMode
import com.exanthiax.ecobattlepass.passes.model.LayoutMode
import wiki.ecohub.core.plugin.EcoPlugin

/** The tiers menu options in config.yml, read on each reload. */
class TierMenuSettings(private val plugin: EcoPlugin) {
    @Volatile
    var layoutMode = LayoutMode.COMBINED
        private set

    @Volatile
    var emptyDisplayMode = EmptyDisplayMode.NORMAL
        private set

    @Volatile
    var openAtCurrentTier = true
        private set

    @Volatile
    var maxItemAmount = DEFAULT_MAX_ITEM_AMOUNT
        private set

    fun reload() {
        val config = plugin.configYml

        layoutMode = LayoutMode.fromConfig(config.getStringOrNull("tiers-gui.layout"), plugin.logger)
        emptyDisplayMode =
            EmptyDisplayMode.fromConfig(config.getStringOrNull("tiers-gui.empty-tier-display-mode"), plugin.logger)
        openAtCurrentTier = !config.has("tiers-gui.open-at-current-tier") ||
            config.getBool("tiers-gui.open-at-current-tier")
        maxItemAmount = if (config.has("tiers-gui.buttons.max-item-amount")) {
            validMaxItemAmount(config.getInt("tiers-gui.buttons.max-item-amount"))
        } else {
            DEFAULT_MAX_ITEM_AMOUNT
        }
    }

    private fun validMaxItemAmount(amount: Int): Int {
        if (amount in 1..MAX_STACK) {
            return amount
        }

        plugin.logger.warning(
            "Invalid tiers-gui.buttons.max-item-amount: $amount. Must be between 1 and 99. Defaulting to 64."
        )
        return DEFAULT_MAX_ITEM_AMOUNT
    }

    private companion object {
        const val DEFAULT_MAX_ITEM_AMOUNT = 64
        const val MAX_STACK = 99
    }
}

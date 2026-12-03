package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import wiki.ecohub.config.Config

/**
 * The item, name and lore of one tier button: the tier's own track override, then its own
 * override, then the track's config.yml button, then the shared config.yml button.
 */
class TierButtonDisplay(
    private val config: Config,
    private val tier: BattlePassTier,
    private val track: TierTrack,
    private val key: String
) {
    private val basePath = track.configKey?.let { "tiers-gui.buttons.$it.$key" } ?: "tiers-gui.buttons.$key"

    fun item(): String = string("item")

    fun name(): String = string("name")

    private val trackLorePath = track.configKey?.let { "display.$it.$key.lore" }

    fun lore(): List<String> = when {
        trackLorePath != null && tier.config.has(trackLorePath) -> tier.config.getStrings(trackLorePath)

        tier.config.has("display.$key.lore") -> tier.config.getStrings("display.$key.lore")
        config.has("$basePath.lore") -> config.getStrings("$basePath.lore")
        else -> config.getStrings("tiers-gui.buttons.$key.lore")
    }

    private fun string(name: String): String =
        track.configKey?.let { tier.config.getStringOrNull("display.$it.$key.$name") }
            ?: tier.config.getStringOrNull("display.$key.$name")
            ?: config.getStringOrNull("$basePath.$name")
            ?: config.getString("tiers-gui.buttons.$key.$name")
}

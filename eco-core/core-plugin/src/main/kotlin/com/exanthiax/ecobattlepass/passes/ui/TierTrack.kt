package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.passes.model.TierType

/** One row of tiers in the tiers menu: a single [type] track, or both tracks when null. */
class TierTrack(
    val type: TierType?,
    val patternPath: String,
    val legacyPatternPath: String?
) {
    /** The `free-track` or `premium-track` config section, or null for both. */
    val configKey: String?
        get() = type?.let { "${it.name.lowercase()}-track" }

    companion object {
        val COMBINED = TierTrack(
            type = null,
            patternPath = "tiers-gui.layouts.combined.pattern",
            legacyPatternPath = "tiers-gui.mask.progression-pattern"
        )
        val FREE = TierTrack(
            type = TierType.FREE,
            patternPath = "tiers-gui.layouts.split.free-pattern",
            legacyPatternPath = "tiers-gui.split.free-pattern"
        )
        val PREMIUM =
            TierTrack(
                type = TierType.PREMIUM,
                patternPath = "tiers-gui.layouts.split.premium-pattern",
                legacyPatternPath = "tiers-gui.split.premium-pattern"
            )
    }
}

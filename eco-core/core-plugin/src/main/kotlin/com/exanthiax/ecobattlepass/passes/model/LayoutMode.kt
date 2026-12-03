package com.exanthiax.ecobattlepass.passes.model

import java.util.logging.Logger

/** If the tiers menu shows one row of tiers, or the free and premium tracks apart. */
enum class LayoutMode(private val configKey: String) {
    COMBINED("combined"),
    SPLIT("split");

    companion object {
        private val BY_KEY = entries.associateBy { it.configKey }

        fun fromConfig(value: String?, logger: Logger): LayoutMode {
            value ?: return COMBINED

            return BY_KEY[value.lowercase()] ?: COMBINED.also {
                logger.warning(
                    "Invalid tiers-gui layout: '$value'. " +
                        "Defaulting to COMBINED. Valid options: ${BY_KEY.keys.joinToString()}"
                )
            }
        }
    }
}

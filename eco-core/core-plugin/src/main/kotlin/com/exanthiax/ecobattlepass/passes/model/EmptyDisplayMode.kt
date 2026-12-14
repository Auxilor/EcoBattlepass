package com.exanthiax.ecobattlepass.passes.model

import java.util.logging.Logger

/** How the tiers menu shows a tier with nothing on its track. */
enum class EmptyDisplayMode(private val configKey: String) {
    NORMAL("normal"),
    HIDDEN("hidden"),
    HIDDEN_BEHIND_LEVEL("hidden-behind-level"),
    BEHIND_LEVEL("behind-level"),
    ALL_CLAIMED("all"),
    ICON("icon");

    /** The button key for an empty tier whose level state is [levelKey]; [NORMAL] keeps it. */
    fun keyFor(levelKey: String, unlocked: Boolean): String = when (this) {
        NORMAL -> levelKey
        HIDDEN -> "hidden"
        HIDDEN_BEHIND_LEVEL -> if (unlocked) "hidden" else levelKey
        BEHIND_LEVEL -> if (unlocked) "claimed" else levelKey
        ALL_CLAIMED -> "claimed"
        ICON -> "no-reward"
    }

    companion object {
        private val BY_KEY = entries.associateBy { it.configKey }

        fun fromConfig(value: String?, logger: Logger): EmptyDisplayMode {
            value ?: return NORMAL

            return BY_KEY[value.lowercase()] ?: NORMAL.also {
                logger.warning(
                    "Invalid empty-tier-display-mode: '$value'. " +
                        "Defaulting to NORMAL. Valid options: ${BY_KEY.keys.joinToString()}"
                )
            }
        }
    }
}

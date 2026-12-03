package com.exanthiax.ecobattlepass.api.reward

interface Reward {
    val id: String

    /** The display name, unformatted. */
    val displayName: String

    /** The lore lines, unformatted. */
    val lore: List<String>
}

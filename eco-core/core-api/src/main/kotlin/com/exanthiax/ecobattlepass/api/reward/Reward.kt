package com.exanthiax.ecobattlepass.api.reward

/** A reward that can be given to a player. */
interface Reward {
    /** The reward's id. */
    val id: String

    /** The display name, unformatted. */
    val displayName: String

    /** The lore lines, unformatted. */
    val lore: List<String>
}

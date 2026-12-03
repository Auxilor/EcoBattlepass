package com.exanthiax.ecobattlepass.api.pass

interface BattlePass {
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The highest tier a player can reach. */
    val maxTier: Int
}

package com.exanthiax.ecobattlepass.passes.service

/** How players reach a battle pass. */
class PassAccess(
    /** The permission that gives premium, formatted. */
    val premiumPermission: String,
    /** The name of the battle pass's own command. */
    val command: String
)

package com.exanthiax.ecobattlepass.api.pass

import java.time.LocalDateTime

/** A battle pass: a season of tiers with free and premium rewards. */
interface BattlePass {
    /** The pass's id. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The highest tier a player can reach. */
    val maxTier: Int

    /** When the season starts. */
    val startDate: LocalDateTime

    /** When the season ends. */
    val endDate: LocalDateTime

    /** True while the season is running. */
    val isActive: Boolean

    /** The name of the pass's own command. */
    val command: String

    /** The permission that gives premium access. */
    val premiumPermission: String

    /** The tiers, in order, including those with no rewards. */
    val tiers: List<BattlePassTier>

    /** The tier numbered [number], or else the first one above it. */
    fun getTier(number: Int): BattlePassTier?
}

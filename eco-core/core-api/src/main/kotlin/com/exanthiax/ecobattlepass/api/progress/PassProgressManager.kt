package com.exanthiax.ecobattlepass.api.progress

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Reads and changes players' battle pass progress. */
interface PassProgressManager {
    /**
     * Get a player's current tier.
     *
     * @param player The player.
     * @param pass The battle pass.
     * @return The tier.
     */
    fun getTier(player: OfflinePlayer, pass: BattlePass): Int

    /** XP towards the next tier. */
    fun getXp(player: OfflinePlayer, pass: BattlePass): Double

    /** How far towards the next tier, from 0 to 1. */
    fun getProgress(player: Player, pass: BattlePass): Double

    /** Gives XP, levelling up as it goes; [withMultipliers] applies the player's XP multipliers. */
    fun giveXp(player: Player, pass: BattlePass, xp: Double, withMultipliers: Boolean = true)

    /** @return False if the level-up event was cancelled. */
    fun giveTiers(player: Player, pass: BattlePass, amount: Int): Boolean

    /** @return False if the level-up event was cancelled. */
    fun setTier(player: Player, pass: BattlePass, tier: Int): Boolean

    /**
     * Get if a player has premium access, from stored data or the pass's premium permission.
     *
     * @param player The player.
     * @param pass The battle pass.
     * @return If the player has premium.
     */
    fun hasPremium(player: Player, pass: BattlePass): Boolean

    /**
     * Give or take away a player's premium access.
     *
     * @param player The player.
     * @param pass The battle pass.
     * @param premium True to give premium, false to take it away.
     */
    fun setPremium(player: Player, pass: BattlePass, premium: Boolean)

    /** Clears the player's tier, XP, claims, and quest progress in the pass. */
    fun reset(player: OfflinePlayer, pass: BattlePass)
}

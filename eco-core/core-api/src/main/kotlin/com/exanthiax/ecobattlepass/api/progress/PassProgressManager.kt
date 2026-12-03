package com.exanthiax.ecobattlepass.api.progress

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

interface PassProgressManager {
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

    fun hasPremium(player: Player, pass: BattlePass): Boolean

    fun setPremium(player: Player, pass: BattlePass, premium: Boolean)

    /** Clears the player's tier, XP, claims, and quest progress in the pass. */
    fun reset(player: OfflinePlayer, pass: BattlePass)
}

package com.exanthiax.ecobattlepass.passes.service.progression

import com.exanthiax.ecobattlepass.passes.service.BattlePass
import org.bukkit.OfflinePlayer
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.Profile
import wiki.ecohub.game.entity.player.profile

/** Reads and writes what a player has in each battle pass. */
class PassProgressStore {
    fun tier(player: OfflinePlayer, pass: BattlePass): Int = player.profile.read(pass.keys.tier)

    fun setTier(player: OfflinePlayer, pass: BattlePass, tier: Int) {
        player.profile.write(pass.keys.tier, tier)
    }

    fun currentXp(player: OfflinePlayer, pass: BattlePass): Double = player.profile.read(pass.keys.xp)

    fun setXp(player: OfflinePlayer, pass: BattlePass, xp: Double) {
        player.profile.write(pass.keys.xp, xp)
    }

    fun receivedTiers(player: OfflinePlayer, pass: BattlePass): List<String> =
        player.profile.read(pass.keys.receivedTiers)

    fun setReceivedTiers(player: OfflinePlayer, pass: BattlePass, tiers: List<String>) {
        player.profile.write(pass.keys.receivedTiers, tiers.distinct())
    }

    fun premiumFlag(player: OfflinePlayer, pass: BattlePass): Boolean = player.profile.read(pass.keys.premium)

    fun setPremiumFlag(player: OfflinePlayer, pass: BattlePass, premium: Boolean) {
        player.profile.write(pass.keys.premium, premium)
    }

    /** Puts the tier, XP and received tiers back to their defaults; premium is kept. */
    fun reset(profile: Profile, pass: BattlePass) {
        profile.writeDefault(pass.keys.tier)
        profile.writeDefault(pass.keys.xp)
        profile.writeDefault(pass.keys.receivedTiers)
    }

    private fun <T : Any> Profile.writeDefault(key: PersistentDataKey<T>) {
        write(key, key.defaultValue)
    }
}

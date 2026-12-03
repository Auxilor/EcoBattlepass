package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.api.pass.BattlePass as BattlePassApi
import com.exanthiax.ecobattlepass.api.progress.PassProgressManager
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' tiers, XP and premium access, for the API. */
class PassProgressService(
    private val passes: BattlePassService,
    private val store: PassProgressStore,
    private val progression: ProgressionService,
    private val premium: PremiumService,
    private val resets: PassResetService
) : PassProgressManager {
    override fun getTier(player: OfflinePlayer, pass: BattlePassApi): Int = store.tier(player, passes.loaded(pass))

    override fun getXp(player: OfflinePlayer, pass: BattlePassApi): Double =
        store.currentXp(player, passes.loaded(pass))

    override fun getProgress(player: Player, pass: BattlePassApi): Double =
        progression.progress(player, passes.loaded(pass))

    override fun giveXp(player: Player, pass: BattlePassApi, xp: Double, withMultipliers: Boolean) {
        progression.giveXp(player, passes.loaded(pass), xp, withMultipliers)
    }

    override fun giveTiers(player: Player, pass: BattlePassApi, amount: Int): Boolean =
        progression.giveTiers(player, passes.loaded(pass), amount)

    override fun setTier(player: Player, pass: BattlePassApi, tier: Int): Boolean =
        progression.setTier(player, passes.loaded(pass), tier)

    override fun hasPremium(player: Player, pass: BattlePassApi): Boolean =
        premium.hasPremium(player, passes.loaded(pass))

    override fun setPremium(player: Player, pass: BattlePassApi, premium: Boolean) {
        this.premium.setPremium(player, passes.loaded(pass), premium)
    }

    override fun reset(player: OfflinePlayer, pass: BattlePassApi) {
        resets.reset(player, passes.loaded(pass))
    }
}

package com.exanthiax.ecobattlepass.api.claim

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import com.exanthiax.ecobattlepass.api.pass.ReceivedTierState
import com.exanthiax.ecobattlepass.api.pass.TierType
import org.bukkit.entity.Player

interface TierClaimsManager {
    fun getClaimState(player: Player, pass: BattlePass, tier: Int): ReceivedTierState

    /** How many unlocked tiers still have something to claim. */
    fun getClaimableCount(player: Player, pass: BattlePass): Int

    /**
     * Claims an unlocked tier as the `claim` command does: both tracks when [track] is null.
     *
     * @return True if anything was claimed.
     */
    fun claim(player: Player, pass: BattlePass, tier: Int, track: TierType? = null): Boolean

    /** @return How many tiers were claimed. */
    fun claimAll(player: Player, pass: BattlePass, track: TierType? = null): Int
}

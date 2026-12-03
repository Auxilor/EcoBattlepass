package com.exanthiax.ecobattlepass.passes.service.claim

import com.exanthiax.ecobattlepass.api.claim.TierClaimsManager
import com.exanthiax.ecobattlepass.api.pass.BattlePass as BattlePassApi
import com.exanthiax.ecobattlepass.api.pass.ReceivedTierState
import com.exanthiax.ecobattlepass.api.pass.TierType
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import org.bukkit.entity.Player

/** Players' claimed tiers, and claiming them, for the API. */
class TierClaimService(
    private val passes: BattlePassService,
    private val claims: ClaimService,
    private val requests: ClaimRequestService
) : TierClaimsManager {
    override fun getClaimState(player: Player, pass: BattlePassApi, tier: Int): ReceivedTierState =
        claims.state(player, passes.loaded(pass), tier)

    override fun getClaimableCount(player: Player, pass: BattlePassApi): Int =
        claims.claimable(player, passes.loaded(pass))

    override fun claim(player: Player, pass: BattlePassApi, tier: Int, track: TierType?): Boolean =
        requests.claim(player, passes.loaded(pass), tier, commandTrack(track)).outcome == ClaimOutcome.CLAIMED

    override fun claimAll(player: Player, pass: BattlePassApi, track: TierType?): Int =
        requests.claimAll(player, passes.loaded(pass), commandTrack(track)).claimed

    private fun commandTrack(track: TierType?): String? = track?.run { name.lowercase() }
}

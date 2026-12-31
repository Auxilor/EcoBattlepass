package wiki.ecohub.ecobattlepass.passes.service.claim

import wiki.ecohub.ecobattlepass.api.claim.TierClaimsManager
import wiki.ecohub.ecobattlepass.api.pass.BattlePass as BattlePassApi
import wiki.ecohub.ecobattlepass.api.pass.ReceivedTierState
import wiki.ecohub.ecobattlepass.api.pass.TierType
import wiki.ecohub.ecobattlepass.passes.service.BattlePassService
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

package wiki.ecohub.ecobattlepass.passes.service.claim

import wiki.ecohub.ecobattlepass.api.event.PlayerTierClaimEvent
import wiki.ecohub.ecobattlepass.api.pass.ReceivedTierState
import wiki.ecohub.ecobattlepass.api.pass.TierType
import wiki.ecohub.ecobattlepass.core.event.EventDispatcher
import wiki.ecohub.ecobattlepass.passes.model.TierClaims
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.BattlePassTier
import wiki.ecohub.ecobattlepass.passes.service.PremiumService
import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
import wiki.ecohub.ecobattlepass.rewards.service.RewardService
import org.bukkit.entity.Player

/** Which tiers a player has claimed, and claiming them. */
class ClaimService(
    private val store: PassProgressStore,
    private val premium: PremiumService,
    private val rewards: RewardService,
    private val events: EventDispatcher,
    private val countsEmptyTiers: () -> Boolean = { true }
) {
    /** The claim state of the tier numbered [tier], or of the first tier above it. */
    fun state(player: Player, pass: BattlePass, tier: Int): ReceivedTierState {
        val passTier = pass.getTier(tier) ?: return ReceivedTierState.NOT_RECEIVED

        return TierClaims.state(
            store.receivedTiers(player, pass),
            passTier.saveIds,
            hasFreeRewards = passTier.hasRewards(TierType.FREE),
            hasPremiumRewards = passTier.hasRewards(TierType.PREMIUM)
        )
    }

    /**
     * How many unlocked tiers still have something [player] can claim. A tier with no rewards counts
     * only when [countsEmptyTiers], as the tiers menu shows it claimable then.
     */
    fun claimable(player: Player, pass: BattlePass): Int {
        val playerTier = store.tier(player, pass)
        val countsEmpty = countsEmptyTiers()

        return pass.tiers.count { tier ->
            val isCounted = (countsEmpty || tier.rewards.isNotEmpty()) && playerTier >= tier.number
            isCounted && when (state(player, pass, tier.number)) {
                ReceivedTierState.RECEIVED -> false
                ReceivedTierState.RECEIVED_FREE -> premium.hasPremium(player, pass)
                ReceivedTierState.RECEIVED_PREMIUM, ReceivedTierState.NOT_RECEIVED -> true
            }
        }
    }

    /** Claims every side of [tier] not claimed yet that [player] may have. */
    fun claimBoth(player: Player, pass: BattlePass, tier: BattlePassTier) {
        val received = store.receivedTiers(player, pass)
        val claimedFree = tier.saveIds.free in received
        val claimedPremium = tier.saveIds.premium in received

        val toGrant = tier.rewards.filter { reward ->
            premium.allows(player, pass, reward.type) &&
                !(claimedFree && reward.type == TierType.FREE) &&
                !(claimedPremium && reward.type == TierType.PREMIUM)
        }

        store.setReceivedTiers(
            player,
            pass,
            TierClaims.afterClaimingBoth(received, tier.saveIds, premium.hasPremium(player, pass))
        )

        toGrant.forEach { rewards.grant(player, it.reward, tier.number) }
        events.dispatch(PlayerTierClaimEvent(player, pass, tier, null))
    }

    fun claimPremium(player: Player, pass: BattlePass, tier: BattlePassTier) {
        store.setReceivedTiers(
            player,
            pass,
            TierClaims.afterClaimingPremium(store.receivedTiers(player, pass), tier.saveIds)
        )
        grantTrack(player, pass, tier, TierType.PREMIUM)
    }

    fun claimFree(player: Player, pass: BattlePass, tier: BattlePassTier) {
        store.setReceivedTiers(
            player,
            pass,
            TierClaims.afterClaimingFree(store.receivedTiers(player, pass), tier.saveIds)
        )
        grantTrack(player, pass, tier, TierType.FREE)
    }

    private fun grantTrack(player: Player, pass: BattlePass, tier: BattlePassTier, type: TierType) {
        tier.rewards.filter { it.type == type }.forEach { rewards.grant(player, it.reward, tier.number) }
        events.dispatch(PlayerTierClaimEvent(player, pass, tier, type))
    }
}

package com.exanthiax.ecobattlepass.passes.service.claim

import com.exanthiax.ecobattlepass.passes.model.ClaimAction
import com.exanthiax.ecobattlepass.passes.model.ClaimRules
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import org.bukkit.entity.Player

/** Claims asked for by the `claim` command, on the `free`, `premium` or both tracks. */
class ClaimRequestService(
    private val store: PassProgressStore,
    private val premium: PremiumService,
    private val claims: ClaimService
) {
    fun claim(player: Player, pass: BattlePass, tierNumber: Int, track: String?): ClaimResult {
        val tier = pass.getTier(tierNumber)

        return when {
            tier == null -> ClaimResult(ClaimOutcome.TIER_NOT_FOUND)
            tierNumber > store.tier(player, pass) -> ClaimResult(ClaimOutcome.NOT_UNLOCKED)
            else -> claimUnlocked(player, pass, tier, tierNumber, track)
        }
    }

    fun claimAll(player: Player, pass: BattlePass, track: String?): ClaimResult {
        val hasPremium = premium.hasPremium(player, pass)
        val playerTier = store.tier(player, pass)
        val actions = pass.tiers
            .filter { it.number <= playerTier }
            .map { it to ClaimRules.decide(claims.state(player, pass, it.number), track, hasPremium) }

        return when {
            track == "premium" && !hasPremium -> ClaimResult(ClaimOutcome.NO_PREMIUM)
            actions.any { it.second == ClaimAction.INVALID_TRACK } -> ClaimResult(ClaimOutcome.INVALID_TRACK)
            else -> claimEach(player, pass, actions)
        }
    }

    private fun claimUnlocked(
        player: Player,
        pass: BattlePass,
        tier: BattlePassTier,
        tierNumber: Int,
        track: String?
    ): ClaimResult {
        val action = ClaimRules.decide(claims.state(player, pass, tierNumber), track, premium.hasPremium(player, pass))
        val refusal = refusalOf(action)

        if (refusal == null) {
            apply(player, pass, tier, action)
        }

        return refusal?.let { ClaimResult(it) } ?: ClaimResult(ClaimOutcome.CLAIMED, 1)
    }

    private fun claimEach(
        player: Player,
        pass: BattlePass,
        actions: List<Pair<BattlePassTier, ClaimAction>>
    ): ClaimResult {
        val claimed = actions.count { (tier, action) -> apply(player, pass, tier, action) }

        return if (claimed == 0) {
            ClaimResult(ClaimOutcome.NOTHING_TO_CLAIM)
        } else {
            ClaimResult(ClaimOutcome.CLAIMED, claimed)
        }
    }

    private fun refusalOf(action: ClaimAction): ClaimOutcome? = when (action) {
        ClaimAction.ALREADY_CLAIMED -> ClaimOutcome.ALREADY_CLAIMED
        ClaimAction.NO_PREMIUM -> ClaimOutcome.NO_PREMIUM
        ClaimAction.INVALID_TRACK -> ClaimOutcome.INVALID_TRACK
        ClaimAction.BOTH, ClaimAction.FREE, ClaimAction.PREMIUM -> null
    }

    private fun apply(player: Player, pass: BattlePass, tier: BattlePassTier, action: ClaimAction): Boolean =
        when (action) {
            ClaimAction.BOTH -> true.also { claims.claimBoth(player, pass, tier) }
            ClaimAction.FREE -> true.also { claims.claimFree(player, pass, tier) }
            ClaimAction.PREMIUM -> true.also { claims.claimPremium(player, pass, tier) }
            ClaimAction.ALREADY_CLAIMED, ClaimAction.NO_PREMIUM, ClaimAction.INVALID_TRACK -> false
        }
}

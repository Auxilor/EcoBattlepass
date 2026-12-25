package wiki.ecohub.ecobattlepass.passes.service.progression

import wiki.ecohub.ecobattlepass.api.event.PlayerBPExpGainEvent
import wiki.ecohub.ecobattlepass.core.event.EventDispatcher
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.curve.LevelChange
import wiki.ecohub.modules.progression.curve.LevelProgression
import wiki.ecohub.modules.progression.curve.StopReason
import java.util.logging.Logger

/** Battle pass XP and tiers. */
class ProgressionService(
    private val store: PassProgressStore,
    private val events: EventDispatcher,
    private val multiplier: (Player) -> Double,
    private val logger: Logger
) {
    /** How far [player] is towards their next tier, from 0 to 1. */
    fun progress(player: Player, pass: BattlePass): Double {
        val tier = store.tier(player, pass)

        return LevelProgression.progressFraction(
            currentXp = store.currentXp(player, pass),
            required = pass.levels.curve.xpToReach(tier + 1),
            atMaxLevel = tier >= pass.maxTier
        )
    }

    /** Gives XP through [PlayerBPExpGainEvent]. */
    fun giveXp(player: Player, pass: BattlePass, xp: Double, withMultipliers: Boolean = true) {
        val amount = if (withMultipliers) xp * multiplier(player) else xp
        val event = BattlePassXpGainEvent(player, pass, amount, !withMultipliers)

        if (events.dispatch(event)) {
            giveExactXp(player, pass, event.amount)
        }
    }

    /**
     * Gives exactly [xp], levelling up through each tier it reaches. A cancelled level-up stops
     * the climb and banks the XP of the tiers not granted.
     */
    fun giveExactXp(player: Player, pass: BattlePass, xp: Double) {
        if (!xp.isFinite() || xp <= 0.0) {
            logger.warning("Refused a non-positive BP xp grant of $xp for ${pass.id}")
            return
        }

        val startLevel = store.tier(player, pass)
        val change = LevelProgression.progress(
            curve = pass.levels.curve,
            currentLevel = startLevel,
            currentXp = store.currentXp(player, pass),
            amount = xp
        )

        if (change.stopReason == StopReason.INVALID_REQUIREMENT) {
            pass.levels.brokenLevelWarnings.warnOnce(change.newLevel + 1)
        }

        val gained = change.levelsGained ?: return store.setXp(player, pass, change.newXp)
        var committed = startLevel

        for (level in gained) {
            if (!events.dispatch(BattlePassLevelUpEvent(player, pass, level))) {
                break
            }

            store.setTier(player, pass, level)
            committed = level
        }

        store.setXp(player, pass, if (committed == change.newLevel) change.newXp else refund(pass, change, committed))
    }

    /** Gives tiers one at a time, each resetting XP to 0, stopping at the max tier or a cancelled level-up. */
    fun giveExactTiers(player: Player, pass: BattlePass, amount: Int) {
        repeat(amount) {
            val current = store.tier(player, pass)
            val next = (current + 1).coerceAtMost(pass.maxTier)

            if (next == current || pass.getTier(next) == null) {
                return
            }

            store.setTier(player, pass, next)
            store.setXp(player, pass, 0.0)

            if (!events.dispatch(BattlePassLevelUpEvent(player, pass, next))) {
                store.setTier(player, pass, current)
                return
            }
        }
    }

    /** Sets the tier to [tier] unless the level-up event is cancelled. */
    fun setTier(player: Player, pass: BattlePass, tier: Int): Boolean {
        if (!events.dispatch(BattlePassLevelUpEvent(player, pass, tier))) {
            return false
        }

        store.setTier(player, pass, tier)
        return true
    }

    /** Adds [amount] tiers, stopping at the max tier, unless the level-up event is cancelled. */
    fun giveTiers(player: Player, pass: BattlePass, amount: Int): Boolean {
        val current = store.tier(player, pass)

        return current < pass.maxTier && setTier(player, pass, (current + amount).coerceAtMost(pass.maxTier))
    }

    private fun refund(pass: BattlePass, change: LevelChange, committed: Int): Double {
        var refunded = change.newXp

        for (level in committed + 1..change.newLevel) {
            val cost = pass.levels.curve.xpToReach(level)

            if (!cost.isFinite()) {
                break
            }

            refunded += cost
        }

        return refunded
    }
}

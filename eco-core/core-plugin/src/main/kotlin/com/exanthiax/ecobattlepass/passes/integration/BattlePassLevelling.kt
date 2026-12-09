package com.exanthiax.ecobattlepass.passes.integration

import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.progression.BattlePassLevelUpEvent
import com.exanthiax.ecobattlepass.passes.service.progression.BattlePassXpGainEvent
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.LevelledKind

/**
 * Battlepasses as a levelled kind, levelling in tiers: `has_battlepass_tier`,
 * `tier_up_battlepass`, `gain_battlepass_xp`, `give_battlepass_xp` (with `exact`) and
 * `battlepass_xp_multiplier`.
 */
class BattlePassLevelling(
    private val passes: BattlePassService,
    private val store: PassProgressStore,
    private val progression: ProgressionService
) : LevelledKind<BattlePass>(
    name = "battlepass",
    plural = "battlepasses",
    levelUpEvent = BattlePassLevelUpEvent::class.java,
    xpGainEvent = BattlePassXpGainEvent::class.java,
    levelWord = "tier",
    exactXp = true
) {
    override fun get(id: String): BattlePass? = passes.getPass(id)

    override fun all(): Collection<BattlePass> = passes.getPasses()

    override fun levelOf(player: Player, levelled: BattlePass): Int = store.tier(player, levelled)

    override fun giveXp(player: Player, levelled: BattlePass, amount: Double) {
        progression.giveXp(player, levelled, amount)
    }

    override fun giveExactXp(player: Player, levelled: BattlePass, amount: Double) {
        progression.giveExactXp(player, levelled, amount)
    }
}

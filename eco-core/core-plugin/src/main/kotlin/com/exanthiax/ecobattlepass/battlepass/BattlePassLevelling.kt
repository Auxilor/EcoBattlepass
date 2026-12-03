package com.exanthiax.ecobattlepass.battlepass

import com.exanthiax.ecobattlepass.api.events.PlayerBPExpGainEvent
import com.exanthiax.ecobattlepass.api.events.PlayerTierLevelUpEvent
import com.exanthiax.ecobattlepass.api.getTier
import com.exanthiax.ecobattlepass.api.giveBPExperience
import com.exanthiax.ecobattlepass.api.giveExactBPExperience
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.LevelledKind

/**
 * Battlepasses as a levelled kind, levelling in tiers: `has_battlepass_tier`,
 * `tier_up_battlepass`, `gain_battlepass_xp`, `give_battlepass_xp` (with `exact`) and
 * `battlepass_xp_multiplier`.
 */
internal object BattlePassLevelling : LevelledKind<BattlePass>(
    name = "battlepass",
    plural = "battlepasses",
    levelUpEvent = PlayerTierLevelUpEvent::class.java,
    xpGainEvent = PlayerBPExpGainEvent::class.java,
    levelWord = "tier",
    exactXp = true
) {
    override fun get(id: String): BattlePass? = BattlePasses.getByID(id)

    override fun all(): Collection<BattlePass> = BattlePasses.values()

    override fun levelOf(player: Player, levelled: BattlePass): Int = player.getTier(levelled)

    override fun giveXp(player: Player, levelled: BattlePass, amount: Double) {
        player.giveBPExperience(levelled, amount)
    }

    override fun giveExactXp(player: Player, levelled: BattlePass, amount: Double) {
        player.giveExactBPExperience(levelled, amount)
    }
}

package com.exanthiax.ecobattlepass.passes.service.progression

import com.exanthiax.ecobattlepass.api.event.PlayerBPExpGainEvent
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.XpGainEvent

/** [PlayerBPExpGainEvent] as the progression module's XP gain event, for the battlepass levelled kind. */
class BattlePassXpGainEvent(
    player: Player,
    val pass: BattlePass,
    amount: Double,
    isMultiply: Boolean
) : PlayerBPExpGainEvent(player, pass, amount, isMultiply), XpGainEvent<BattlePass> {
    override val levelled: BattlePass
        get() = pass

    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }
}

package com.exanthiax.ecobattlepass.passes.service.progression

import com.exanthiax.ecobattlepass.api.event.PlayerTierLevelUpEvent
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.LevelUpEvent

/** [PlayerTierLevelUpEvent] as the progression module's level-up event, for the battlepass levelled kind. */
class BattlePassLevelUpEvent(
    player: Player,
    val pass: BattlePass,
    level: Int
) : PlayerTierLevelUpEvent(player, pass, level), LevelUpEvent<BattlePass> {
    override val levelled: BattlePass
        get() = pass

    override val newLevel: Int
        get() = level
}

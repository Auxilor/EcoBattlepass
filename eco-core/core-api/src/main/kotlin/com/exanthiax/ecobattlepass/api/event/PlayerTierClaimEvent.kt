package com.exanthiax.ecobattlepass.api.event

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import com.exanthiax.ecobattlepass.api.pass.BattlePassTier
import com.exanthiax.ecobattlepass.api.pass.TierType
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player claimed a tier: one [track], or both when it is null. Fired after the rewards were given. */
class PlayerTierClaimEvent(
    player: Player,
    val battlepass: BattlePass,
    val tier: BattlePassTier,
    val track: TierType?
) : PlayerEvent(player) {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

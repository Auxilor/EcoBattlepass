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
    /** The battle pass. */
    val battlepass: BattlePass,
    /** The tier that was claimed. */
    val tier: BattlePassTier,
    /** The track claimed, or null for both. */
    val track: TierType?
) : PlayerEvent(player) {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list shared by every instance of this event. */
    companion object {
        private val handlerList = HandlerList()

        /** Bukkit's static handler list lookup. */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

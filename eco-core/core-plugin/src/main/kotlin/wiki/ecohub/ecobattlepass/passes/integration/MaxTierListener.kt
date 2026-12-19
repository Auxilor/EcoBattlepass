package wiki.ecohub.ecobattlepass.passes.integration

import wiki.ecohub.ecobattlepass.api.event.PlayerBPExpGainEvent
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Stops XP gains in a battle pass the player is at the max tier of. */
class MaxTierListener(private val store: PassProgressStore) : Listener {
    @EventHandler(priority = EventPriority.HIGHEST)
    fun handleBPExp(event: PlayerBPExpGainEvent) {
        val pass = event.battlepass as? BattlePass ?: return

        if (store.tier(event.player, pass) >= pass.maxTier) {
            event.isCancelled = true
        }
    }
}

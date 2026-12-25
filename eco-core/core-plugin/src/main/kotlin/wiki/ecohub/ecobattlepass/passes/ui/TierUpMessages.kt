package wiki.ecohub.ecobattlepass.passes.ui

import wiki.ecohub.ecobattlepass.api.event.PlayerTierLevelUpEvent
import wiki.ecohub.ecobattlepass.display.PassText
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound

/** Tells the player about each tier they reach. */
class TierUpMessages(
    private val plugin: EcoPlugin,
    private val text: PassText
) : Listener {
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handleBPLevelUp(event: PlayerTierLevelUpEvent) {
        val pass = event.battlepass as? BattlePass ?: return

        event.player.sendMessage(text.render(plugin.langYml.getMessage("tier-up"), pass, event.player, event.level))
        PlayableSound.create(plugin.configYml.getSubsection("sound.tier-up"))?.playTo(event.player)
    }
}

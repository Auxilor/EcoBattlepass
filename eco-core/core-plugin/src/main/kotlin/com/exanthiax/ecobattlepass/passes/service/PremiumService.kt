package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.api.event.PlayerPremiumChangeEvent
import com.exanthiax.ecobattlepass.api.pass.TierType
import com.exanthiax.ecobattlepass.core.event.EventDispatcher
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import org.bukkit.entity.Player
import org.bukkit.permissions.PermissionAttachment
import org.bukkit.plugin.Plugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Premium access: the pass's premium permission, or the premium flag a command set, which is
 * also given to the player as that permission while they are online.
 */
class PremiumService(
    private val plugin: Plugin,
    private val store: PassProgressStore,
    private val events: EventDispatcher
) {
    private val attachments = ConcurrentHashMap<UUID, PermissionAttachment>()

    fun hasPremium(player: Player, pass: BattlePass): Boolean =
        player.hasPermission(pass.access.premiumPermission) || store.premiumFlag(player, pass)

    /** If [player] may have what is on the [type] track. */
    fun allows(player: Player, pass: BattlePass, type: TierType): Boolean =
        type == TierType.FREE || hasPremium(player, pass)

    /** Sets the premium flag, then fires [PlayerPremiumChangeEvent]. */
    fun setPremium(player: Player, pass: BattlePass, premium: Boolean) {
        store.setPremiumFlag(player, pass, premium)
        applyPermission(player, pass, premium)
        events.dispatch(PlayerPremiumChangeEvent(player, pass, premium))
    }

    /** Gives [player] the premium permission of every pass they have the premium flag for. */
    fun applyFlags(player: Player, passes: Collection<BattlePass>) {
        for (pass in passes) {
            if (store.premiumFlag(player, pass)) {
                applyPermission(player, pass, true)
            }
        }
    }

    fun forget(player: Player) {
        attachments.remove(player.uniqueId)
    }

    private fun applyPermission(player: Player, pass: BattlePass, premium: Boolean) {
        val attachment = attachments.compute(player.uniqueId) { _, existing ->
            existing?.takeIf { it.permissible === player } ?: player.addAttachment(plugin)
        } ?: return
        attachment.setPermission(pass.access.premiumPermission, premium)
        player.recalculatePermissions()
    }
}

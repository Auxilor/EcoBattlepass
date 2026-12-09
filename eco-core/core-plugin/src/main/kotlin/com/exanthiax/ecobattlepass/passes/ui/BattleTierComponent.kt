package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.passes.integration.TierMenuSettings
import com.exanthiax.ecobattlepass.passes.model.EmptyDisplayMode
import com.exanthiax.ecobattlepass.api.pass.ReceivedTierState
import com.exanthiax.ecobattlepass.api.pass.TierType
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.rewards.ui.displayNameFor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.menus.component.LevelComponent
import wiki.ecohub.modules.menus.component.LevelState
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.openMenu
import wiki.ecohub.ui.placeholder.placeholderContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/** One track of tiers in the tiers menu, claimed by clicking. */
class BattleTierComponent(
    private val context: TierMenuContext,
    private val settings: TierMenuSettings,
    private val cache: TierItemCache,
    private val pass: BattlePass,
    private val track: TierTrack
) : LevelComponent() {
    private val config = context.plugin.configYml

    override val pattern: List<String> = config.getStrings(track.patternPath)
        .ifEmpty { track.legacyPatternPath?.let { config.getStrings(it) }.orEmpty() }

    override val maxLevel = pass.maxTier

    override val updatesLive = true

    private val itemCache = ConcurrentHashMap<LevelState, ConcurrentHashMap<Int, ItemStack>>()

    override fun getLevelItem(player: Player, menu: Menu, level: Int, levelState: LevelState): ItemStack {
        val key = resolveKey(player, level, levelState)

        if (key == "hidden") {
            return ItemStack(Material.AIR)
        }

        val item = { cache.get(player.uniqueId, level, track.type) { buildItem(player, level, key) } }

        return if (levelState != LevelState.IN_PROGRESS) {
            itemCache.getOrPut(levelState) { ConcurrentHashMap() }.getOrPut(level) { item() }
        } else {
            item()
        }
    }

    override fun getLevelState(player: Player, level: Int): LevelState {
        val tier = context.store.tier(player, pass)

        return when {
            level <= tier -> LevelState.UNLOCKED
            level == tier + 1 -> LevelState.IN_PROGRESS
            else -> LevelState.LOCKED
        }
    }

    override fun onLevelClick(player: Player, menu: Menu, level: Int, levelState: LevelState) {
        when (val key = resolveKey(player, level, levelState)) {
            "unlocked", "unlocked-free", "premium-required" -> {
                val tier = pass.getTier(level) ?: return

                if (key == "premium-required") {
                    sendPremiumRequired(player, level, tier)
                } else {
                    claim(player, level, levelState, tier, key == "unlocked")
                }
            }

            "locked", "in-progress" -> {
                PlayableSound.create(config.getSubsection("sound.reward-locked"))?.playTo(player)
            }
        }
    }

    private fun resolveKey(player: Player, level: Int, levelState: LevelState): String {
        val tier = pass.getTier(level)
        val mode = settings.emptyDisplayMode
        val unlocked = levelState == LevelState.UNLOCKED

        return when {
            tier == null -> mode.keyFor(levelState.key, unlocked)
            !hasRewardsOnTrack(tier) && mode != EmptyDisplayMode.NORMAL -> mode.keyFor(levelState.key, unlocked)
            !unlocked -> levelState.key
            else -> claimKey(player, level, levelState)
        }
    }

    private fun claimKey(player: Player, level: Int, levelState: LevelState): String {
        val state = context.claims.state(player, pass, level)
        val premium = { context.premium.hasPremium(player, pass) }

        return when (track.type) {
            TierType.FREE -> if (state.hasFree()) "claimed" else "unlocked"
            TierType.PREMIUM -> when {
                state.hasPremium() -> "claimed"
                premium() -> "unlocked"
                else -> "premium-required"
            }

            null -> when (state) {
                ReceivedTierState.RECEIVED -> "claimed"
                ReceivedTierState.RECEIVED_FREE -> if (premium()) "unlocked-free" else "premium-required"
                ReceivedTierState.RECEIVED_PREMIUM -> "unlocked"
                ReceivedTierState.NOT_RECEIVED -> levelState.key
            }
        }
    }

    private fun hasRewardsOnTrack(tier: BattlePassTier): Boolean =
        track.type?.let { tier.hasRewards(it) } ?: tier.rewards.isNotEmpty()

    private fun buildItem(player: Player, level: Int, key: String): ItemStack {
        val tier = pass.getTier(level) ?: BattlePassTier.empty(level)
        val display = TierButtonDisplay(config, tier, track, key)

        val amountExpression = config.getString("tiers-gui.buttons.item-amount")
            .replace(oldValue = "%level%", newValue = level.toString())
        val amount = evaluateExpression(amountExpression, placeholderContext(player = player))
            .roundToInt()
            .coerceIn(minimumValue = 1, maximumValue = settings.maxItemAmount)
        val name = context.lore.format(listOf(display.name()), pass, tier, player, track.type).firstOrNull()

        val item = ItemStackBuilder(Items.lookup(context.text.render(display.item(), tier, pass, player)))
            .setDisplayName(name.orEmpty())
            .addLoreLines(context.lore.format(display.lore(), pass, tier, player, track.type))
            .setAmount(amount)
            .build()

        if (Prerequisite.HAS_PAPER.isMet && settings.maxItemAmount > DEFAULT_STACK) {
            item.itemMeta = item.itemMeta.apply { setMaxStackSize(settings.maxItemAmount) }
        }

        return item
    }

    private fun sendPremiumRequired(player: Player, level: Int, tier: BattlePassTier) {
        val reward = tier.rewards.firstOrNull { it.type == TierType.PREMIUM } ?: return
        val rewardName = reward.reward.displayNameFor(player)

        player.sendMessage(
            context.text.render(context.plugin.langYml.getMessage("premium-required"), tier, pass, player)
                .replace(oldValue = "%tier%", newValue = level.toString())
                .replace(oldValue = "%reward%", newValue = rewardName)
        )
        PlayableSound.create(config.getSubsection("sound.premium-required"))?.playTo(player)
    }

    private fun claim(player: Player, level: Int, levelState: LevelState, tier: BattlePassTier, unlocked: Boolean) {
        cache.invalidate(player.uniqueId, level)
        itemCache[levelState]?.remove(level)

        when (track.type) {
            TierType.FREE -> context.claims.claimFree(player, pass, tier)
            TierType.PREMIUM -> context.claims.claimPremium(player, pass, tier)
            null -> if (unlocked) {
                context.claims.claimBoth(player, pass, tier)
            } else {
                context.claims.claimPremium(player, pass, tier)
            }
        }

        player.openMenu?.refresh(player)
    }

    private fun ReceivedTierState.hasFree() =
        this == ReceivedTierState.RECEIVED || this == ReceivedTierState.RECEIVED_FREE

    private fun ReceivedTierState.hasPremium() =
        this == ReceivedTierState.RECEIVED || this == ReceivedTierState.RECEIVED_PREMIUM

    private companion object {
        const val DEFAULT_STACK = 64
    }
}

package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.display.MenuNavigation
import com.exanthiax.ecobattlepass.display.customSlots
import com.exanthiax.ecobattlepass.passes.integration.TierMenuSettings
import com.exanthiax.ecobattlepass.passes.model.LayoutMode
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import org.bukkit.entity.Player
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlot
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.menu.MenuLayer
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.ui.text.formatEco

/** The tiers menu, from `tiers-gui` in config.yml. */
class BattleTiersMenu(
    private val context: TierMenuContext,
    private val settings: TierMenuSettings,
    private val cache: TierItemCache,
    private val navigation: MenuNavigation
) {
    fun open(player: Player, pass: BattlePass, backButton: Boolean = false) {
        val config = context.plugin.configYml
        val format = { line: String -> context.text.render(line, pass, player) }
        val tracks = when (settings.layoutMode) {
            LayoutMode.SPLIT -> listOf(TierTrack.FREE, TierTrack.PREMIUM)
            LayoutMode.COMBINED -> listOf(TierTrack.COMBINED)
        }.map { BattleTierComponent(context, settings, cache, pass, it) }
        val markerPattern = TierMarkerComponent.patternOrNull(context.plugin)
            .takeIf { settings.layoutMode == LayoutMode.SPLIT }
        val marker = markerPattern?.let { TierMarkerComponent(context, pass, it, settings.maxItemAmount) }
        val markers = marker.takeIf {
            marker != null &&
                settings.markersMatchTiers(markerSlots = marker.levelsPerPage, tierSlots = tracks.first().levelsPerPage)
        }

        menu(config.getStrings("tiers-gui.mask.pattern").size) {
            setTitle(format(config.getString("tiers-gui.title")).replace(
                oldValue = "%pass%",
                newValue = pass.name
            ).formatEco())

            maxPages(tracks.maxOf { it.pages })

            setMask(config, "tiers-gui")

            tracks.forEach { addComponent(1, 1, it) }
            markers?.let { addComponent(1, 1, it) }

            if (settings.openAtCurrentTier) {
                defaultPage { tracks.first().getPageOf(context.store.tier(it, pass)).coerceAtLeast(1) }
            }

            if (backButton) {
                addComponent(
                    ConfigButton(
                        config.getSubsection(PREVIOUS_PAGE),
                        state = "active",
                        layer = MenuLayer.LOWER,
                        format = format
                    ) { _, _, _, _ ->
                        navigation.openPass(player, pass)
                    }
                )
            }

            addPageChangers(format, backButton)

            addComponent(
                closeButton(
                    config.getSubsection("tiers-gui.buttons.close"),
                    defaultItem = "barrier",
                    enabledByDefault = false,
                    format = format
                )
            )

            customSlots(config, "tiers-gui.buttons.custom-slots", format).forEach { addCustomSlot(it) }
        }.open(player)
    }

    private fun MenuBuilder.addPageChangers(format: (String) -> String, backButton: Boolean) {
        val config = context.plugin.configYml
        val sound = PlayableSound.create(config.getSubsection("sound.page-turn"))

        addPageChanger(
            config,
            PREVIOUS_PAGE,
            PageChanger.Direction.BACKWARDS,
            sound,
            format = format,
            hideInactive = backButton
        )
        addPageChanger(config, "tiers-gui.buttons.next-page", PageChanger.Direction.FORWARDS, sound, format = format)
    }

    private companion object {
        const val PREVIOUS_PAGE = "tiers-gui.buttons.prev-page"
    }
}

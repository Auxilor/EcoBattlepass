package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.display.MenuNavigation
import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.display.customSlots
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlot
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.ui.text.formatEco

/** The battle pass's main menu, from `battlepass-gui` in config.yml. */
class BattlePassMenu(
    private val plugin: EcoPlugin,
    private val store: PassProgressStore,
    private val text: PassText,
    private val lore: TierLore,
    private val navigation: MenuNavigation
) {
    fun open(player: Player, pass: BattlePass) {
        val config = plugin.configYml
        val format = { line: String -> text.render(line, pass, player) }
        val clickSound = PlayableSound.create(config.getSubsection("sound.gui-click-sound"))
        val tier = BattlePassTier.empty(store.tier(player, pass))

        menu(config.getStrings("battlepass-gui.mask.pattern").size) {
            setTitle(format(config.getString("battlepass-gui.title")).replace(
                oldValue = "%pass%",
                newValue = pass.name
            ).formatEco())

            setMask(config, "battlepass-gui")

            addComponent(
                ConfigButton(
                    config.getSubsection("battlepass-gui.buttons.tiers"),
                    lore = lore.format(config.getStrings("battlepass-gui.buttons.tiers.lore"), pass, tier, player),
                    format = format,
                    sound = clickSound
                ) { _, _, _, _ ->
                    navigation.openTiers(player, pass, true)
                }
            )

            addComponent(
                ConfigButton(
                    config.getSubsection("battlepass-gui.buttons.quests"),
                    format = format,
                    sound = clickSound
                ) { _, _, _, _ ->
                    navigation.openCategories(player, pass, true)
                }
            )

            addComponent(
                closeButton(
                    config.getSubsection("battlepass-gui.buttons.close"),
                    enabledByDefault = false,
                    format = format
                )
            )

            customSlots(config, "battlepass-gui.buttons.custom-slots", format).forEach { addCustomSlot(it) }
        }.open(player)
    }
}

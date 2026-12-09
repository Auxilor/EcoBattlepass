package com.exanthiax.ecobattlepass.quests.ui

import com.exanthiax.ecobattlepass.display.CategoryText
import com.exanthiax.ecobattlepass.display.MenuNavigation
import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.display.customSlots
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlot
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.MenuLayer
import wiki.ecohub.modules.menus.page.MaskPages
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.ui.text.formatEco

/** A pass's quest categories, from `categories-gui` in config.yml. */
class CategoriesMenu(
    private val plugin: EcoPlugin,
    private val categories: CategoryService,
    private val passText: PassText,
    private val categoryText: CategoryText,
    private val navigation: MenuNavigation
) {
    fun open(player: Player, pass: BattlePass, backButton: Boolean = false) {
        val config = plugin.configYml
        val format = { line: String -> passText.render(line, pass, player) }
        val pattern = config.getStrings("categories-gui.mask.pattern")
        val pages = MaskPages(pattern, 'c', categories.forPass(pass))
        val sound = PlayableSound.create(config.getSubsection("sound.page-turn"))

        menu(pattern.size) {
            setTitle(format(config.getString("categories-gui.title")).formatEco())

            maxPages(pages.count)

            addPageChanger(
                config,
                PREVIOUS_PAGE,
                PageChanger.Direction.BACKWARDS,
                sound,
                format = format,
                hideInactive = backButton
            )
            addPageChanger(
                config,
                "categories-gui.buttons.next-page",
                PageChanger.Direction.FORWARDS,
                sound,
                format = format
            )

            for (page in 1..pages.count) {
                addPage(page) {
                    setMask(config, "categories-gui")

                    pages.fill(this, page) { categorySlot(it, player, backButton) }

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

                    customSlots(config, "categories-gui.buttons.custom-slots", format).forEach { addCustomSlot(it) }

                    addComponent(closeButton(
                        config.getSubsection("categories-gui.buttons.close"),
                        enabledByDefault = false,
                        format = format
                    ))
                }
            }
        }.open(player)
    }

    private fun categorySlot(category: Category, player: Player, backButton: Boolean) =
        slot(categoryText.displayItem(category, player)) {
            onLeftClick { _, _ ->
                if (category.isActive) {
                    PlayableSound.create(plugin.configYml.getSubsection("sound.gui-click-sound"))?.playTo(player)
                    navigation.openQuests(player, category, backButton)
                }
            }
        }

    private companion object {
        const val PREVIOUS_PAGE = "categories-gui.buttons.prev-page"
    }
}

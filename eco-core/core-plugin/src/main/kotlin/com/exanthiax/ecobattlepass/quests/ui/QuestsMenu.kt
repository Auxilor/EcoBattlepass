package com.exanthiax.ecobattlepass.quests.ui

import com.exanthiax.ecobattlepass.display.CategoryText
import com.exanthiax.ecobattlepass.display.MenuNavigation
import com.exanthiax.ecobattlepass.display.customSlots
import com.exanthiax.ecobattlepass.quests.service.category.Category
import org.bukkit.ChatColor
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

/** A category's quests, from `quests-gui` in config.yml. */
class QuestsMenu(
    private val plugin: EcoPlugin,
    private val categoryText: CategoryText,
    private val icons: QuestIcon,
    private val navigation: MenuNavigation
) {
    fun open(player: Player, category: Category, backButton: Boolean = false) {
        val config = plugin.configYml
        val format = { line: String -> categoryText.render(line, category, player) }
        val pattern = config.getStrings("quests-gui.mask.pattern")
        val pages = MaskPages(pattern, 'q', category.quests)
        val sound = PlayableSound.create(config.getSubsection("sound.page-turn"))

        @Suppress("DEPRECATION")
        val title = config.getString("quests-gui.title")
            .replace(oldValue = "%category%", newValue = ChatColor.stripColor(category.display.title) ?: category.id)
            .replace(oldValue = "%pass%", newValue = category.pass.name)

        menu(pattern.size) {
            setTitle(format(title).formatEco())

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
                "quests-gui.buttons.next-page",
                PageChanger.Direction.FORWARDS,
                sound,
                format = format
            )

            for (page in 1..pages.count) {
                addPage(page) {
                    setMask(config, "quests-gui")

                    pages.fill(this, page) { slot(icons.item(it, player)) }

                    if (backButton) {
                        addComponent(
                            ConfigButton(
                                config.getSubsection(PREVIOUS_PAGE),
                                state = "active",
                                layer = MenuLayer.LOWER,
                                format = format
                            ) { _, _, _, _ ->
                                navigation.openCategories(player, category.pass, true)
                            }
                        )
                    }

                    customSlots(config, "quests-gui.buttons.custom-slots", format).forEach { addCustomSlot(it) }

                    addComponent(closeButton(
                        config.getSubsection("quests-gui.buttons.close"),
                        enabledByDefault = false,
                        format = format
                    ))
                }
            }
        }.open(player)
    }

    private companion object {
        const val PREVIOUS_PAGE = "quests-gui.buttons.prev-page"
    }
}

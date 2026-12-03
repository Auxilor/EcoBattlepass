package com.exanthiax.ecobattlepass.quests.ui

import com.exanthiax.ecobattlepass.display.CategoryText
import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound

/** Tells the player they completed a quest. */
class QuestMessages(
    private val plugin: EcoPlugin,
    private val icons: QuestIcon,
    private val categoryText: CategoryText,
    private val passText: PassText
) {
    fun sendCompleted(player: Player, quest: ActiveQuest) {
        val message = plugin.langYml.getMessage("quest-complete").replace(
            oldValue = "%quest%",
            newValue = icons.name(quest, player)
        )

        player.sendMessage(
            passText.render(categoryText.render(message, quest.category, player), quest.category.pass, player)
        )
        PlayableSound.create(plugin.configYml.getSubsection("sound.quest-complete"))?.playTo(player)
    }
}

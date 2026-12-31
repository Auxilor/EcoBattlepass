package wiki.ecohub.ecobattlepass.quests.ui

import wiki.ecohub.ecobattlepass.display.CategoryText
import wiki.ecohub.ecobattlepass.display.TaskText
import wiki.ecohub.ecobattlepass.quests.service.quest.ActiveQuest
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.ui.text.formatEco

/** A quest's icon in the quests menu, from `quests-icon` in config.yml. */
class QuestIcon(
    private val plugin: EcoPlugin,
    private val categoryText: CategoryText,
    private val taskText: TaskText
) {
    fun item(quest: ActiveQuest, player: Player): ItemStack =
        ItemStackBuilder(Items.lookup(quest.definition.display.item.replace(
            oldValue = "%player%",
            newValue = player.name
        )).getItem().clone())
            .setDisplayName(name(quest, player))
            .addLoreLines(lore(quest, player))
            .build()

    fun name(quest: ActiveQuest, player: Player): String =
        plugin.configYml.getString("quests-icon.name")
            .replace(oldValue = "%quest_name%", newValue = quest.definition.display.name)
            .formatEco(player, true)

    private fun lore(quest: ActiveQuest, player: Player): List<String> =
        plugin.configYml.getStrings("quests-icon.lore").flatMap { line ->
            when {
                line.contains("%quest_description%") ->
                    quest.definition.display.description.map { description ->
                        line.replace(oldValue = "%quest_description%", newValue = description)
                    }

                line.contains("%quest_tasks%") -> tasks(quest, player)
                line.contains("%quest_tier%") ->
                    listOf(line.replace(
                        oldValue = "%quest_tier%",
                        newValue = plugin.langYml.getFormattedString(
                            "pass-type.${quest.definition.tier.name.lowercase()}"
                        )
                    ))

                line.contains("%quest_timer%") -> listOf(line.replace(
                    oldValue = "%quest_timer%",
                    newValue = timer(quest)
                ))
                else -> listOf(line.formatEco(player, true))
            }
        }.formatEco(player, true)

    private fun tasks(quest: ActiveQuest, player: Player): List<String> {
        val separator = plugin.configYml.getStrings("quests-icon.tasks-separator").formatEco(player, true)

        return quest.tasks.flatMap { taskText.iconDescription(it, player) + separator }
    }

    private fun timer(quest: ActiveQuest): String =
        plugin.configYml.getString("quests-icon.timer-format.${categoryText.statusKey(quest.category)}")
            .replace(oldValue = "%time%", newValue = categoryText.displayableTime(quest.category))
}

package com.exanthiax.ecobattlepass.display

import com.exanthiax.ecobattlepass.core.text.replaceEach
import com.exanthiax.ecobattlepass.core.time.DurationFormatter
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import java.time.LocalDateTime
import java.time.OffsetDateTime
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.ui.text.formatEco

/** Fills category placeholders such as `%category_name%`, `%completed%` and `%time%` into text. */
class CategoryText(
    private val plugin: EcoPlugin,
    private val quests: QuestCompletionService,
    private val durations: DurationFormatter
) {
    fun render(input: String, category: Category, player: Player): String = input
        .replaceEach(
            "%category_name%" to category.display.name,
            "%category_id%" to category.id,
            "%pass%" to category.pass.name,
            "%pass_id%" to category.pass.id,
            "%completed%" to quests.completedIn(player, category).toString(),
            "%total%" to category.quests.size.toString(),
            "%time%" to displayableTime(category)
        )
        .formatEco(player = player, formatPlaceholders = true)

    fun render(inputs: List<String>, category: Category, player: Player): List<String> =
        inputs.map { render(it, category, player) }

    fun displayItem(category: Category, player: Player): ItemStack =
        ItemStackBuilder(Items.lookup(render(category.display.item, category, player)).getItem().clone())
            .setDisplayName(render(category.display.name, category, player))
            .addLoreLines(render(category.display.lore, category, player))
            .build()

    /** What the category timer counts down to: `start`, `reset`, `end`, or `none`. */
    fun statusKey(category: Category): String = category.schedule.statusKey(LocalDateTime.now(), category.isActive)

    fun displayableTime(category: Category): String {
        if (statusKey(category) == "none") {
            return plugin.langYml.getFormattedString("infinity")
        }

        return durations.format(
            category.schedule.millisLeft(
                LocalDateTime.now(),
                category.isActive,
                OffsetDateTime.now().offset,
                System.currentTimeMillis()
            )
        )
    }
}

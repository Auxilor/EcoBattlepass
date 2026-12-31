package wiki.ecohub.ecobattlepass.quests.integration

import wiki.ecohub.ecobattlepass.api.event.PlayerQuestCompleteEvent
import wiki.ecohub.ecobattlepass.passes.service.progression.ProgressionService
import wiki.ecohub.ecobattlepass.quests.service.quest.ActiveQuest
import wiki.ecohub.ecobattlepass.quests.ui.QuestMessages
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

/** Announces a completed quest, then gives its battle pass XP. */
class QuestCompleteListener(
    private val messages: QuestMessages,
    private val progression: ProgressionService
) : Listener {
    @EventHandler(priority = EventPriority.HIGH)
    fun handleQuest(event: PlayerQuestCompleteEvent) {
        val quest = event.quest as? ActiveQuest ?: return

        messages.sendCompleted(event.player, quest)
        progression.giveXp(event.player, quest.category.pass, quest.definition.points.toDouble())
    }
}

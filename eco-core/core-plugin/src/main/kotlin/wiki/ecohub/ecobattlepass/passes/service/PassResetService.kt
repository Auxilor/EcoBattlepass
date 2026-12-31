package wiki.ecohub.ecobattlepass.passes.service

import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
import wiki.ecohub.ecobattlepass.quests.service.category.CategoryService
import wiki.ecohub.ecobattlepass.quests.service.quest.QuestCompletionService
import org.bukkit.OfflinePlayer
import wiki.ecohub.game.entity.player.profile

/** Clears a player's progress in a battle pass: tier, XP, claimed tiers and every quest in its categories. */
class PassResetService(
    private val store: PassProgressStore,
    private val categories: CategoryService,
    private val quests: QuestCompletionService
) {
    fun reset(player: OfflinePlayer, pass: BattlePass) {
        val profile = player.profile

        for (category in categories.forPass(pass)) {
            category.quests.forEach { quests.reset(profile, it) }
        }

        store.reset(profile, pass)
    }
}

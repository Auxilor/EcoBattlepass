package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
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

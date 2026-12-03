package com.exanthiax.ecobattlepass.api

import com.exanthiax.ecobattlepass.api.claim.TierClaimsManager
import com.exanthiax.ecobattlepass.api.pass.BattlePassesManager
import com.exanthiax.ecobattlepass.api.progress.PassProgressManager
import com.exanthiax.ecobattlepass.api.quest.CategoriesManager
import com.exanthiax.ecobattlepass.api.quest.QuestProgressManager
import com.exanthiax.ecobattlepass.api.reward.RewardsManager
import org.bukkit.Bukkit

interface EcoBattlePassApi {
    /** Every battle pass. */
    val passes: BattlePassesManager

    /** Players' tiers, XP and premium access. */
    val progress: PassProgressManager

    /** Players' claimed tiers, and claiming them. */
    val claims: TierClaimsManager

    /** Every quest category, with its quests and tasks. */
    val categories: CategoriesManager

    /** Players' quest and task progress. */
    val quests: QuestProgressManager

    /** Every reward, and giving one to a player. */
    val rewards: RewardsManager

    companion object {
        @JvmStatic
        fun get(): EcoBattlePassApi =
            Bukkit.getServicesManager().load(EcoBattlePassApi::class.java) ?: error("EcoBattlePass is not enabled")
    }
}

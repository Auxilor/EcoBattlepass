package wiki.ecohub.ecobattlepass.api

import wiki.ecohub.ecobattlepass.api.claim.TierClaimsManager
import wiki.ecohub.ecobattlepass.api.pass.BattlePassesManager
import wiki.ecohub.ecobattlepass.api.progress.PassProgressManager
import wiki.ecohub.ecobattlepass.api.quest.CategoriesManager
import wiki.ecohub.ecobattlepass.api.quest.QuestProgressManager
import wiki.ecohub.ecobattlepass.api.reward.RewardsManager
import org.bukkit.Bukkit

/**
 * Entry point to the EcoBattlePass API.
 *
 * Registered with the Bukkit services manager while the plugin is enabled.
 */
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

    /** Static access to the registered API. */
    companion object {
        /**
         * Get the registered API.
         *
         * @return The API.
         * @throws IllegalStateException If EcoBattlePass is not enabled.
         */
        @JvmStatic
        fun get(): EcoBattlePassApi =
            Bukkit.getServicesManager().load(EcoBattlePassApi::class.java) ?: error("EcoBattlePass is not enabled")
    }
}

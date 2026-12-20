package wiki.ecohub.ecobattlepass.core.api

import wiki.ecohub.ecobattlepass.api.EcoBattlePassApi
import wiki.ecohub.ecobattlepass.api.claim.TierClaimsManager
import wiki.ecohub.ecobattlepass.api.pass.BattlePassesManager
import wiki.ecohub.ecobattlepass.api.progress.PassProgressManager
import wiki.ecohub.ecobattlepass.api.quest.CategoriesManager
import wiki.ecohub.ecobattlepass.api.quest.QuestProgressManager
import wiki.ecohub.ecobattlepass.api.reward.RewardsManager

/** The API, as registered with the services manager. */
class EcoBattlePassServices(
    override val passes: BattlePassesManager,
    override val progress: PassProgressManager,
    override val claims: TierClaimsManager,
    override val categories: CategoriesManager,
    override val quests: QuestProgressManager,
    override val rewards: RewardsManager
) : EcoBattlePassApi

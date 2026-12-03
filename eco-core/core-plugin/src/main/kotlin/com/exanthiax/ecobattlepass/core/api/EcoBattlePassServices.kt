package com.exanthiax.ecobattlepass.core.api

import com.exanthiax.ecobattlepass.api.EcoBattlePassApi
import com.exanthiax.ecobattlepass.api.claim.TierClaimsManager
import com.exanthiax.ecobattlepass.api.pass.BattlePassesManager
import com.exanthiax.ecobattlepass.api.progress.PassProgressManager
import com.exanthiax.ecobattlepass.api.quest.CategoriesManager
import com.exanthiax.ecobattlepass.api.quest.QuestProgressManager
import com.exanthiax.ecobattlepass.api.reward.RewardsManager

/** The API, as registered with the services manager. */
class EcoBattlePassServices(
    override val passes: BattlePassesManager,
    override val progress: PassProgressManager,
    override val claims: TierClaimsManager,
    override val categories: CategoriesManager,
    override val quests: QuestProgressManager,
    override val rewards: RewardsManager
) : EcoBattlePassApi

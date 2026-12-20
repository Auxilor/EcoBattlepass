package wiki.ecohub.ecobattlepass.passes.service

import wiki.ecohub.ecobattlepass.api.pass.TierReward as TierRewardApi
import wiki.ecohub.ecobattlepass.api.pass.TierType
import wiki.ecohub.ecobattlepass.rewards.service.Reward

/** A reward on one track of a tier. */
class TierReward(override val type: TierType, override val reward: Reward) : TierRewardApi

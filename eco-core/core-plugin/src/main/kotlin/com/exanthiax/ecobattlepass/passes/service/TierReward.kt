package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.api.pass.TierReward as TierRewardApi
import com.exanthiax.ecobattlepass.api.pass.TierType
import com.exanthiax.ecobattlepass.rewards.service.Reward

/** A reward on one track of a tier. */
class TierReward(override val type: TierType, override val reward: Reward) : TierRewardApi

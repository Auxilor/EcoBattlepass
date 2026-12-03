package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.passes.model.TierType
import com.exanthiax.ecobattlepass.rewards.service.Reward

/** A reward on one track of a tier. */
class TierReward(val type: TierType, val reward: Reward)

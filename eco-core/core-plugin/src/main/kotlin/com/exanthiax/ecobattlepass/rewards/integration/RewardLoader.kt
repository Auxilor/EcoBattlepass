package com.exanthiax.ecobattlepass.rewards.integration

import com.exanthiax.ecobattlepass.core.error.LoadContext
import com.exanthiax.ecobattlepass.core.registry.ConfigLoader
import com.exanthiax.ecobattlepass.rewards.service.Reward
import wiki.ecohub.config.Config
import wiki.ecohub.rules.effect.Effects

class RewardLoader : ConfigLoader<Reward> {
    override fun load(id: String, config: Config, context: LoadContext): Reward = Reward(
        id = id,
        displayName = config.getString("display.name"),
        lore = config.getStrings("display.reward-lore"),
        effects = Effects.compileChain(config.getSubsections("effects"), context.violationContext)
    )
}

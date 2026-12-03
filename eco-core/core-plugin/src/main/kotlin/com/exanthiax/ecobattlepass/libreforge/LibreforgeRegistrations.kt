package com.exanthiax.ecobattlepass.libreforge

import com.exanthiax.ecobattlepass.libreforge.conditions.ConditionHasBPPremium
import com.exanthiax.ecobattlepass.libreforge.effects.EffectGiveBPTier
import com.exanthiax.ecobattlepass.libreforge.effects.EffectGiveTaskExp
import com.exanthiax.ecobattlepass.libreforge.effects.EffectSetBPTier
import com.exanthiax.ecobattlepass.libreforge.effects.EffectTaskExpMultiplier
import com.exanthiax.ecobattlepass.libreforge.filters.FilterReward
import com.exanthiax.ecobattlepass.libreforge.filters.FilterTask
import com.exanthiax.ecobattlepass.libreforge.triggers.TriggerBPRewardClaim
import com.exanthiax.ecobattlepass.libreforge.triggers.TriggerBPTaskComplete
import com.exanthiax.ecobattlepass.passes.integration.BattlePassLevelling
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.task.BattleTaskService
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** The pass-side services libreforge nodes act through. */
class PassNodeServices(
    val passes: BattlePassService,
    val premium: PremiumService,
    val progression: ProgressionService,
    val levelling: BattlePassLevelling
)

/** The quest-side services libreforge nodes act through. */
class QuestNodeServices(
    val categories: CategoryService,
    val tasks: BattleTaskService,
    val progress: TaskProgressService
)

/** Every libreforge node EcoBattlePass adds. */
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val passes: PassNodeServices,
    private val quests: QuestNodeServices
) {
    fun register() {
        Effects.register(EffectGiveBPTier(passes.passes, passes.progression))
        Effects.register(EffectGiveTaskExp(passes.passes, quests.categories, quests.progress))
        Effects.register(EffectSetBPTier(passes.passes, passes.progression))
        Effects.register(EffectTaskExpMultiplier(quests.tasks))
        Conditions.register(ConditionHasBPPremium(passes.passes, passes.premium))
        Filters.register(FilterReward)
        Filters.register(FilterTask)
        Triggers.register(TriggerBPRewardClaim)
        Triggers.register(TriggerBPTaskComplete)
        passes.levelling.register(plugin)
    }
}

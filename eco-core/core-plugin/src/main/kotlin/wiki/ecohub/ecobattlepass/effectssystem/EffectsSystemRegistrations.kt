package wiki.ecohub.ecobattlepass.effectssystem

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecobattlepass.effectssystem.conditions.ConditionHasBPPremium
import wiki.ecohub.ecobattlepass.effectssystem.effects.EffectGiveBPTier
import wiki.ecohub.ecobattlepass.effectssystem.effects.EffectGiveTaskExp
import wiki.ecohub.ecobattlepass.effectssystem.effects.EffectSetBPTier
import wiki.ecohub.ecobattlepass.effectssystem.effects.EffectTaskExpMultiplier
import wiki.ecohub.ecobattlepass.effectssystem.filters.FilterReward
import wiki.ecohub.ecobattlepass.effectssystem.filters.FilterTask
import wiki.ecohub.ecobattlepass.effectssystem.triggers.TriggerBPRewardClaim
import wiki.ecohub.ecobattlepass.effectssystem.triggers.TriggerBPTaskComplete
import wiki.ecohub.ecobattlepass.passes.integration.BattlePassLevelling
import wiki.ecohub.ecobattlepass.passes.service.BattlePassService
import wiki.ecohub.ecobattlepass.passes.service.PremiumService
import wiki.ecohub.ecobattlepass.passes.service.progression.ProgressionService
import wiki.ecohub.ecobattlepass.quests.service.category.CategoryService
import wiki.ecohub.ecobattlepass.quests.service.task.BattleTaskService
import wiki.ecohub.ecobattlepass.quests.service.task.TaskProgressService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/** The pass-side services effects system nodes act through. */
class PassNodeServices(
    val passes: BattlePassService,
    val premium: PremiumService,
    val progression: ProgressionService,
    val levelling: BattlePassLevelling
)

/** The quest-side services effects system nodes act through. */
class QuestNodeServices(
    val categories: CategoryService,
    val tasks: BattleTaskService,
    val progress: TaskProgressService
)

/** Every effects system node EcoBattlePass adds. */
class EffectsSystemRegistrations(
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

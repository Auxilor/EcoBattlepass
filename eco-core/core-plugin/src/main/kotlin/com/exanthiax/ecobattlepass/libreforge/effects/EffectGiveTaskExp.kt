package com.exanthiax.ecobattlepass.libreforge.effects

import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigArguments
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectGiveTaskExp(
    private val passes: BattlePassService,
    private val categoryService: CategoryService,
    private val tasks: TaskProgressService
) : Effect<NoCompileData>("give_battlepass_task_exp") {
    override val description = "Gives the player progress towards a specific battlepass task."

    override val categories = setOf("economy")

    override val arguments: ConfigArguments = arguments {
        require(
            name = "amount",
            message = "You must specify the exp amount!",
            description = "The amount of task progress to give.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
        require(
            name = "task",
            message = "You must specify the task to give exp for!",
            description = "The ID of the task to give progress towards.",
            type = ArgType.STRING,
            example = "click_doors"
        )
        require(
            name = "quest",
            message = "You must specify the quest to give exp for!",
            description = "The ID of the quest that the task belongs to.",
            type = ArgType.STRING,
            example = "mining"
        )
        require(
            name = "battlepass",
            message = "You must specify a battlepass!",
            getter = { passId -> passes.getPass(passId) },
            predicate = { battlepass -> battlepass != null }
        )
        describe(
            "battlepass",
            description = "The ID of the battlepass that the quest belongs to.",
            type = ArgType.STRING,
            example = "halloween_pass"
        )
    }

    override val parameters: Set<TriggerParameter> = setOf(TriggerParameter.PLAYER)

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val task = passes.getPass(config.getString("battlepass"))
            ?.let { pass -> categoryService.findQuest(pass, config.getString("quest")) }
            ?.run { tasks.firstOrNull { it.id.equals(config.getString("task"), true) } }

        task?.let { activeTask -> tasks.giveXp(player, activeTask, config.getDoubleFromExpression("amount", player)) }

        return task != null
    }
}

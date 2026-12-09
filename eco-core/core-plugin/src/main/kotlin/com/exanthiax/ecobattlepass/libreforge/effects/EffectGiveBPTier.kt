package com.exanthiax.ecobattlepass.libreforge.effects

import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigArguments
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectGiveBPTier(
    private val passes: BattlePassService,
    private val progression: ProgressionService
) : Effect<NoCompileData>("give_battlepass_tiers") {
    override val description = "Gives the player additional battlepass tiers on top of their current tier."

    override val categories = setOf("economy")

    override val arguments: ConfigArguments = arguments {
        require(
            name = "tiers",
            message = "You must specify the amount of tiers to give!",
            description = "The number of battlepass tiers to give. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level%"
        )
        require(
            name = "battlepass",
            message = "You must specify a battlepass!",
            getter = { passId -> passes.getPass(passId) },
            predicate = { battlepass -> battlepass != null }
        )
        describe(
            "battlepass",
            description = "The ID of the battlepass to give tiers for.",
            type = ArgType.STRING,
            example = "halloween_pass"
        )
    }

    override val parameters: Set<TriggerParameter> = setOf(TriggerParameter.PLAYER)

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        return passes.getPass(config.getString("battlepass"))
            ?.let { pass -> progression.giveTiers(player, pass, config.getIntFromExpression("tiers", player)) } == true
    }
}

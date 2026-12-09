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

class EffectSetBPTier(
    private val passes: BattlePassService,
    private val progression: ProgressionService
) : Effect<NoCompileData>("set_battlepass_tier") {
    override val description = "Sets the player's battlepass tier to the given value."

    override val categories = setOf("economy")

    override val arguments: ConfigArguments = arguments {
        require(
            name = "tier",
            message = "You must specify the tier to set!",
            description = "The battlepass tier to set the player to.",
            type = ArgType.EXPRESSION,
            example = "5 + %level%"
        )
        require(
            name = "battlepass",
            message = "You must specify a battlepass!",
            getter = { passId -> passes.getPass(passId) },
            predicate = { battlepass -> battlepass != null }
        )
        describe(
            "battlepass",
            description = "The ID of the battlepass to set the tier for.",
            type = ArgType.STRING,
            example = "halloween_pass"
        )
    }

    override val parameters: Set<TriggerParameter> = setOf(TriggerParameter.PLAYER)

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        return passes.getPass(config.getString("battlepass"))
            ?.let { pass -> progression.setTier(player, pass, config.getIntFromExpression("tier", player)) } == true
    }
}

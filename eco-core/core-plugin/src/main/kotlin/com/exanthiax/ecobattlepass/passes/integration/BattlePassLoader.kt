package com.exanthiax.ecobattlepass.passes.integration

import com.exanthiax.ecobattlepass.core.error.LoadContext
import com.exanthiax.ecobattlepass.core.persistence.BattlePassDataKeys
import com.exanthiax.ecobattlepass.core.registry.ConfigLoader
import com.exanthiax.ecobattlepass.passes.model.PassSchedule
import com.exanthiax.ecobattlepass.api.pass.TierType
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.passes.service.PassAccess
import com.exanthiax.ecobattlepass.passes.service.PassLevels
import com.exanthiax.ecobattlepass.passes.service.TierReward
import com.exanthiax.ecobattlepass.rewards.service.Reward
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.modules.progression.curve.LevelCurves
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BattlePassLoader(
    private val plugin: EcoPlugin,
    private val keys: BattlePassDataKeys,
    private val findReward: (String) -> Reward?
) : ConfigLoader<BattlePass> {
    override fun load(id: String, config: Config, context: LoadContext): BattlePass {
        val parsed = LevelCurves.parse(
            config.getStringOrNull("battlepass.xp-formula"),
            config.getDoublesOrNull("battlepass.xp-requirements"),
            config.getIntOrNull("battlepass.max-tier"),
            startLevel = 0,
            freeFirstLevel = false
        ) { expression, level ->
            evaluateExpression(expression.replace(oldValue = "%level%", newValue = level.toString()))
        }

        for (problem in parsed.problems) {
            context.violationContext.log(ConfigViolation(
                param = problem.path,
                message = "Battle pass $id: ${problem.message}"
            ))
        }

        val name = config.getFormattedString("name")

        return BattlePass(
            id = id,
            name = name,
            access = PassAccess(
                premiumPermission = config.getFormattedString("battlepass.premium-permission"),
                command = config.getString("battlepass.command")
            ),
            schedule = PassSchedule(
                start = date(config.getString("battlepass.battlepass-start")),
                end = date(config.getString("battlepass.battlepass-end"))
            ),
            levels = PassLevels(parsed.curve, brokenLevelWarnings(id), tiers(id, name, config, parsed.curve, context)),
            keys = keys.forPass(id)
        )
    }

    private fun tiers(
        id: String,
        name: String,
        config: Config,
        curve: LevelCurve,
        context: LoadContext
    ): List<BattlePassTier> {
        val configured = config.getSubsections("tiers").map { tier(id, it, context) }
        val missing = (1..curve.maxLevel)
            .subtract(configured.map { it.number }.toSet())
            .map { BattlePassTier.empty(it) }
        val tiers = (configured + missing).sortedBy { it.number }

        plugin.logger.info("Registered ${tiers.size} tiers (${tiers.count { it.transient }} transient) for pass $name")

        return tiers
    }

    private fun tier(id: String, config: Config, context: LoadContext): BattlePassTier {
        val number = config.getInt("tier")

        val rewards = config.getSubsections("rewards").mapNotNull { reward(id, number, it, context) }

        return BattlePassTier(number, rewards, config, transient = false)
    }

    private fun reward(id: String, number: Int, config: Config, context: LoadContext): TierReward? {
        val rewardId = config.getString("id")
        val reward = findReward(rewardId)
        val type = TierType.entries.firstOrNull { it.name.equals(config.getString("tier"), true) }

        when {
            reward == null -> context.violationContext.log(
                ConfigViolation(
                    param = "id",
                    message = "Battle pass $id tier $number has an unknown reward '$rewardId', skipping it."
                )
            )

            type == null -> context.violationContext.log(
                ConfigViolation(
                    param = "tier",
                    message = "Battle pass $id tier $number reward '$rewardId' has no free or premium tier, " +
                        "skipping it."
                )
            )
        }

        return if (reward != null && type != null) TierReward(type, reward) else null
    }

    private fun brokenLevelWarnings(id: String) = BrokenLevelWarnings(plugin.logger) { level ->
        "Battle pass $id: the xp requirement for tier $level is not usable - " +
            "progression will stop there until the config is fixed"
    }

    private fun date(text: String): LocalDateTime =
        LocalDateTime.parse(text, DateTimeFormatter.ofPattern(plugin.configYml.getString("date-format")))
}

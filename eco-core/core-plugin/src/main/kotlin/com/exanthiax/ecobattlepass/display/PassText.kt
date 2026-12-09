package com.exanthiax.ecobattlepass.display

import com.exanthiax.ecobattlepass.core.text.replaceEach
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import java.time.format.DateTimeFormatter
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.formatWithCommas
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.progression.placeholder.ProgressionPlaceholders
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.text.formatEco

/** Fills battle pass placeholders such as `%pass%`, `%tier%` and `%required_bp_xp%` into text. */
class PassText(
    private val plugin: EcoPlugin,
    private val store: PassProgressStore,
    private val claims: ClaimService,
    private val progression: ProgressionService
) {
    fun render(input: String, pass: BattlePass, player: Player, tier: Int = store.tier(player, pass)): String {
        val result = replace(input, pass, player, tier).formatEco(player = player, formatPlaceholders = true)

        return ProgressionPlaceholders.inject(text = result, type = "tier", value = tier)
    }

    fun render(input: String, tier: BattlePassTier, pass: BattlePass, player: Player): String =
        render(input, pass, player, tier.number)

    /** `pass-type.premium` or `pass-type.free` from lang.yml, by the pass's premium permission only. */
    fun passType(pass: BattlePass, player: Player): String = plugin.langYml.getString(
        if (player.hasPermission(pass.access.premiumPermission)) "pass-type.premium" else "pass-type.free"
    ).formatEco(player = player, formatPlaceholders = true)

    fun progress(pass: BattlePass, player: Player): String =
        (progression.progress(player, pass) * PERCENT).toNiceString()

    fun requiredXp(pass: BattlePass, player: Player): String =
        pass.levels.curve.formatXpToReach(store.tier(player, pass) + 1, plugin)

    /** The XP to the next tier with commas, or `infinity` from lang.yml at the max tier. */
    fun requiredXpForDisplay(pass: BattlePass, player: Player): String {
        val required = pass.levels.curve.xpToReach(store.tier(player, pass) + 1)

        return if (required.isInfinite()) plugin.langYml.getFormattedString("infinity") else required.formatWithCommas()
    }

    fun dateFormatter(): DateTimeFormatter = DateTimeFormatter.ofPattern(plugin.configYml.getString("date-format"))

    private fun replace(input: String, pass: BattlePass, player: Player, tier: Int): String {
        val currentXp = store.currentXp(player, pass)
        val nextTier = tier + 1

        return input
            .replaceEach(
                "%pass%" to pass.name,
                "%pass_id%" to pass.id,
                "%claimable_tiers%" to claims.claimable(player, pass).toNiceString(),
                "%max_tiers%" to pass.maxTier.toNiceString(),
                "%pass_type%" to passType(pass, player),
                "%start_date%" to pass.schedule.start.format(dateFormatter()),
                "%end_date%" to pass.schedule.end.format(dateFormatter()),
                "%percentage_progress%" to progress(pass, player),
                "%current_bp_xp%" to currentXp.toNiceString(),
                "%current_bp_xp_formatted%" to currentXp.formatWithCommas(),
                "%required_bp_xp%" to requiredXp(pass, player),
                "%required_bp_xp_formatted%" to requiredXpForDisplay(pass, player),
                "%tier%" to tier.toNiceString(),
                "%tier_numeral%" to tier.toNumeral(),
                "%next_tier%" to nextTier.toNiceString(),
                "%next_tier_numeral%" to nextTier.toNumeral()
            )
    }

    private companion object {
        const val PERCENT = 100.0
    }
}

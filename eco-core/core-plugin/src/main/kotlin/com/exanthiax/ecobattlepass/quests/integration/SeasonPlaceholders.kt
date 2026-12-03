package com.exanthiax.ecobattlepass.quests.integration

import com.exanthiax.ecobattlepass.core.placeholders.PlaceholderSource
import com.exanthiax.ecobattlepass.core.time.DurationFormatter
import com.exanthiax.ecobattlepass.passes.model.SeasonStatus
import com.exanthiax.ecobattlepass.passes.model.SeasonWeek
import com.exanthiax.ecobattlepass.passes.model.SeasonWeeks
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import java.time.LocalDateTime

/** The quest and season week placeholders of each battle pass, which count its categories. */
class SeasonPlaceholders(
    private val passes: BattlePassService,
    private val categories: CategoryService,
    private val quests: QuestCompletionService,
    private val durations: DurationFormatter
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        passes.getPasses().flatMap { placeholdersFor(plugin, it) }

    private fun placeholdersFor(plugin: EcoPlugin, pass: BattlePass): List<Placeholder> {
        val id = pass.id

        return listOf(
            PlayerPlaceholder(plugin, "completed_quests_$id") { player ->
                categories.forPass(pass).sumOf { quests.completedIn(player, it) }.toString()
            },
            PlayerlessPlaceholder(plugin, "quest_amount_$id") {
                categories.forPass(pass).sumOf { it.quests.size }.toString()
            },
            PlayerlessPlaceholder(plugin, "week_$id") {
                text(plugin, SeasonWeeks.currentWeek(LocalDateTime.now(), pass.schedule, weeks(pass)))
            },
            PlayerlessPlaceholder(plugin, "time_to_next_week_$id") {
                text(plugin, SeasonWeeks.timeToNextWeek(LocalDateTime.now(), pass.schedule, weeks(pass)))
            },
            PlayerlessPlaceholder(plugin, "time_to_season_end_$id") {
                text(plugin, SeasonWeeks.timeToSeasonEnd(LocalDateTime.now(), pass.schedule))
            }
        )
    }

    private fun weeks(pass: BattlePass): List<SeasonWeek> = categories.forPass(pass)
        .filter { it.display.priority > 0 }
        .map { category ->
            SeasonWeek(
                number = category.display.priority,
                start = category.schedule.start,
                end = category.schedule.end,
                active = category.isActive
            )
        }

    private fun text(plugin: EcoPlugin, status: SeasonStatus): String = when (status) {
        SeasonStatus.NotStarted -> plugin.langYml.getFormattedString("season-not-started")
        SeasonStatus.Finished -> plugin.langYml.getFormattedString("season-finished")
        SeasonStatus.WaitingForWeek -> plugin.langYml.getFormattedString("waiting-for-week")
        is SeasonStatus.Week -> status.number.toString()
        is SeasonStatus.NextWeekIn -> durations.format(status.millis)
        is SeasonStatus.EndsIn -> durations.format(status.millis)
    }
}

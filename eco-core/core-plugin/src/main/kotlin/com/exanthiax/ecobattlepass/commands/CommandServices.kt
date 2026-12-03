package com.exanthiax.ecobattlepass.commands

import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.PassResetService
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService

/** What the commands read and change. */
class CommandServices(
    val passes: BattlePassService,
    val categories: CategoryService,
    val progression: ProgressionService,
    val premium: PremiumService,
    val tasks: TaskProgressService,
    val resets: PassResetService
)

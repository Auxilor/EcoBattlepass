package wiki.ecohub.ecobattlepass.commands

import wiki.ecohub.ecobattlepass.passes.service.BattlePassService
import wiki.ecohub.ecobattlepass.passes.service.PassResetService
import wiki.ecohub.ecobattlepass.passes.service.PremiumService
import wiki.ecohub.ecobattlepass.passes.service.progression.ProgressionService
import wiki.ecohub.ecobattlepass.quests.service.category.CategoryService
import wiki.ecohub.ecobattlepass.quests.service.task.TaskProgressService

/** What the commands read and change. */
class CommandServices(
    val passes: BattlePassService,
    val categories: CategoryService,
    val progression: ProgressionService,
    val premium: PremiumService,
    val tasks: TaskProgressService,
    val resets: PassResetService
)

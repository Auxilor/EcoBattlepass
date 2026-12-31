package wiki.ecohub.ecobattlepass.effectssystem.effects

import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.ecobattlepass.api.event.PlayerTaskExpGainEvent
import wiki.ecohub.ecobattlepass.quests.service.task.ActiveTask
import wiki.ecohub.ecobattlepass.quests.service.task.BattleTask
import wiki.ecohub.ecobattlepass.quests.service.task.BattleTaskService
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

class EffectTaskExpMultiplier(
    private val tasks: BattleTaskService
) : MultiMultiplierEffect<BattleTask>("battlepass_task_xp_multiplier") {
    override val description = "Multiplies task XP earned for one or all battlepass tasks while the holder is active."

    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "tasks",
            description = "List of task IDs to apply the multiplier to. If omitted, applies to all tasks.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "tasks"

    override fun getElement(key: String): BattleTask? = tasks.getTask(key)

    override fun getAllElements(): Collection<BattleTask> = tasks.getTasks()

    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerTaskExpGainEvent) {
        val task = event.task as? ActiveTask ?: return

        event.amount *= getMultiplier(event.player.toDispatcher(), task.definition)
    }
}

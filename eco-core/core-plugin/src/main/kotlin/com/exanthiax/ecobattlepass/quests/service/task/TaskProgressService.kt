package com.exanthiax.ecobattlepass.quests.service.task

import com.exanthiax.ecobattlepass.api.event.PlayerTaskCompleteEvent
import com.exanthiax.ecobattlepass.api.event.PlayerTaskExpGainEvent
import com.exanthiax.ecobattlepass.core.event.EventDispatcher
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import org.bukkit.OfflinePlayer
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.rules.counter.Accumulator

/** Task XP and completion. */
class TaskProgressService(
    private val store: TaskStore,
    private val quests: QuestCompletionService,
    private val premium: PremiumService,
    private val events: EventDispatcher,
    private val isDisabledIn: (World) -> Boolean
) {
    fun isCompleted(player: OfflinePlayer, task: ActiveTask): Boolean = store.isCompleted(player, task)

    fun progress(player: OfflinePlayer, task: ActiveTask): Double = store.progress(player, task)

    /** If [player] can progress [task] now: not complete, in an active category and on the quest's track. */
    fun isActive(player: Player, task: ActiveTask): Boolean =
        !store.isCompleted(player, task) &&
            !quests.isCompleted(player, task.quest) &&
            task.quest.category.isActive &&
            canProgress(player, task.quest)

    /** Gives task XP from a counter, through [PlayerTaskExpGainEvent]. */
    fun gainXp(player: Player, task: ActiveTask, amount: Double) {
        val event = PlayerTaskExpGainEvent(player, task, amount)

        if (events.dispatch(event)) {
            giveXp(player, task, event.amount)
        }
    }

    /** Adds task XP, completing the task through [PlayerTaskCompleteEvent] once it has enough. */
    fun giveXp(player: Player, task: ActiveTask, amount: Double) {
        store.addProgress(player, task, amount)

        if (store.progress(player, task) >= task.requiredXp && events.dispatch(PlayerTaskCompleteEvent(player, task))) {
            store.setCompleted(player, task, true)
            quests.check(player, task.quest)
        }
    }

    /** Completes [task] without its event, as the `complete_task` command does. */
    fun complete(player: Player, task: ActiveTask) {
        store.setCompleted(player, task, true)
        quests.check(player, task.quest)
    }

    fun reset(player: OfflinePlayer, task: ActiveTask) {
        store.reset(player.profile, task)
    }

    /** What a task's counters feed while it is bound. */
    fun accumulatorFor(task: ActiveTask): Accumulator = object : Accumulator {
        override fun accept(player: Player, count: Double) {
            if (!task.isBound || isDisabledIn(player.world)) {
                return
            }

            if (task.quest.category.isActive && canProgress(player, task.quest)) {
                quests.check(player, task.quest)
            }

            if (isActive(player, task)) {
                gainXp(player, task, count)
            }
        }
    }

    private fun canProgress(player: Player, quest: ActiveQuest): Boolean =
        premium.allows(player, quest.category.pass, quest.definition.tier)
}

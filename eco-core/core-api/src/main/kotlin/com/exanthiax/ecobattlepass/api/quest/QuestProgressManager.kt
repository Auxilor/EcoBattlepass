package com.exanthiax.ecobattlepass.api.quest

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

interface QuestProgressManager {
    fun isCompleted(player: OfflinePlayer, quest: ActiveQuest): Boolean

    fun isCompleted(player: OfflinePlayer, task: ActiveTask): Boolean

    fun getXp(player: OfflinePlayer, task: ActiveTask): Double

    /** Gives task XP, completing the task once it has enough. */
    fun giveXp(player: Player, task: ActiveTask, amount: Double)

    /** Completes the task without its completion event, as the `complete_task` command does. */
    fun complete(player: Player, task: ActiveTask)

    fun reset(player: OfflinePlayer, task: ActiveTask)
}

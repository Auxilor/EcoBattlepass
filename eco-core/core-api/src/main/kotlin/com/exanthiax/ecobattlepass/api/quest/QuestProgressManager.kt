package com.exanthiax.ecobattlepass.api.quest

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Reads and changes players' quest and task progress. */
interface QuestProgressManager {
    /**
     * Get if a player has completed a quest.
     *
     * @param player The player.
     * @param quest The quest.
     * @return If completed.
     */
    fun isCompleted(player: OfflinePlayer, quest: ActiveQuest): Boolean

    /**
     * Get if a player has completed a task.
     *
     * @param player The player.
     * @param task The task.
     * @return If completed.
     */
    fun isCompleted(player: OfflinePlayer, task: ActiveTask): Boolean

    /**
     * Get a player's XP in a task.
     *
     * @param player The player.
     * @param task The task.
     * @return The XP.
     */
    fun getXp(player: OfflinePlayer, task: ActiveTask): Double

    /** Gives task XP, completing the task once it has enough. */
    fun giveXp(player: Player, task: ActiveTask, amount: Double)

    /** Completes the task without its completion event, as the `complete_task` command does. */
    fun complete(player: Player, task: ActiveTask)

    /**
     * Clear a player's XP and completion for a task.
     *
     * @param player The player.
     * @param task The task.
     */
    fun reset(player: OfflinePlayer, task: ActiveTask)
}

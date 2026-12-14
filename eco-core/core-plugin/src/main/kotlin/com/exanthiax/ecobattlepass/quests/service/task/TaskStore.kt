package com.exanthiax.ecobattlepass.quests.service.task

import org.bukkit.OfflinePlayer
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.Profile
import wiki.ecohub.game.entity.player.profile

/**
 * Reads and writes task progress. Values under the legacy keys are moved to the current keys
 * when read, and retired once every task sharing them has moved.
 */
class TaskStore(private val activeTasks: () -> Sequence<ActiveTask>) {
    fun isCompleted(player: OfflinePlayer, task: ActiveTask): Boolean =
        player.profile.readMigrated(key = task.keys.completed, legacyKey = task.keys.legacyCompleted)

    fun setCompleted(player: OfflinePlayer, task: ActiveTask, completed: Boolean) {
        if (!completed) {
            retireLegacy(player.profile, task)
        }

        player.profile.write(task.keys.completed, completed)
    }

    fun progress(player: OfflinePlayer, task: ActiveTask): Double =
        player.profile.readMigrated(key = task.keys.progress, legacyKey = task.keys.legacyProgress)

    fun addProgress(player: OfflinePlayer, task: ActiveTask, amount: Double) {
        player.profile.write(task.keys.progress, amount + progress(player, task))
    }

    fun reset(profile: Profile, task: ActiveTask) {
        retireLegacy(profile, task)
        profile.write(task.keys.completed, false)
        profile.write(task.keys.progress, 0.0)
        profile.write(task.quest.keys.completed, false)
    }

    private fun retireLegacy(profile: Profile, task: ActiveTask) {
        if (!profile.read(task.keys.legacyCompleted) && profile.read(task.keys.legacyProgress) == 0.0) {
            return
        }

        val sharing = activeTasks().filter { it.keys.legacyCompleted.key == task.keys.legacyCompleted.key }

        for (sharingTask in sharing) {
            profile.readMigrated(key = sharingTask.keys.completed, legacyKey = sharingTask.keys.legacyCompleted)
            profile.readMigrated(key = sharingTask.keys.progress, legacyKey = sharingTask.keys.legacyProgress)
        }

        profile.write(task.keys.legacyCompleted, false)
        profile.write(task.keys.legacyProgress, 0.0)
    }

    private fun <T : Any> Profile.readMigrated(key: PersistentDataKey<T>, legacyKey: PersistentDataKey<T>): T {
        val value = read(key)

        if (value != key.defaultValue) {
            return value
        }

        val legacyValue = read(legacyKey)

        if (legacyValue != legacyKey.defaultValue) {
            write(key, legacyValue)
        }

        return legacyValue
    }
}

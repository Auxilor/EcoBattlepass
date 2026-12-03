package com.exanthiax.ecobattlepass.core.persistence

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every persistent data key the plugin writes, created in one place. */
class BattlePassDataKeys(private val plugin: EcoPlugin) {
    fun forPass(id: String) = PassKeys(
        tier = PersistentDataKey(plugin.createNamespacedKey("bp_tier_$id"), PersistentDataKeyType.INT, 0),
        xp = PersistentDataKey(plugin.createNamespacedKey("bp_pass_exp_$id"), PersistentDataKeyType.DOUBLE, 0.0),
        receivedTiers = PersistentDataKey(
            plugin.createNamespacedKey("bp_tiers_received_$id"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        ),
        premium = PersistentDataKey(plugin.createNamespacedKey("bp_premium_$id"), PersistentDataKeyType.BOOLEAN, false)
    )

    fun forQuest(questId: String, categoryId: String) = QuestKeys(
        completed = PersistentDataKey(
            plugin.createNamespacedKey("${questId}_${categoryId}_quest_completed"),
            PersistentDataKeyType.BOOLEAN,
            false
        ),
        selectedTasks = PersistentDataKey(
            plugin.createNamespacedKey("${questId}_${categoryId}_selected_tasks"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )
    )

    fun forTask(taskId: String, questId: String, categoryId: String) = TaskKeys(
        completed = PersistentDataKey(
            plugin.createNamespacedKey("${taskId}_${questId}_${categoryId}_task_completed"),
            PersistentDataKeyType.BOOLEAN,
            false
        ),
        progress = PersistentDataKey(
            plugin.createNamespacedKey("${taskId}_${questId}_${categoryId}_task_progress"),
            PersistentDataKeyType.DOUBLE,
            0.0
        ),
        legacyCompleted = PersistentDataKey(
            plugin.createNamespacedKey("${taskId}_${questId}_task_completed"),
            PersistentDataKeyType.BOOLEAN,
            false
        ),
        legacyProgress = PersistentDataKey(
            plugin.createNamespacedKey("${taskId}_${questId}_progress"),
            PersistentDataKeyType.DOUBLE,
            0.0
        )
    )

    /** The number of reset intervals a category had passed when it last reset, kept on the server profile. */
    fun lastResetInterval(categoryId: String): PersistentDataKey<Int> =
        PersistentDataKey(plugin.createNamespacedKey("${categoryId}_last_reset_interval"), PersistentDataKeyType.INT, 0)
}

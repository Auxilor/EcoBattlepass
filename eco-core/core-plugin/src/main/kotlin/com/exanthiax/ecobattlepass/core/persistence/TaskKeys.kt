package com.exanthiax.ecobattlepass.core.persistence

import wiki.ecohub.data.PersistentDataKey

/**
 * A task in one quest and category. The legacy keys are from before tasks were kept per
 * category, and are moved to the current keys when read.
 */
class TaskKeys(
    val completed: PersistentDataKey<Boolean>,
    val progress: PersistentDataKey<Double>,
    val legacyCompleted: PersistentDataKey<Boolean>,
    val legacyProgress: PersistentDataKey<Double>
)

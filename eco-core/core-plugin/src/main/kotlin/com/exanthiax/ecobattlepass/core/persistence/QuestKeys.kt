package com.exanthiax.ecobattlepass.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** A quest in one category: completion per player, and the tasks picked for it on the server profile. */
class QuestKeys(
    val completed: PersistentDataKey<Boolean>,
    val selectedTasks: PersistentDataKey<List<String>>
)

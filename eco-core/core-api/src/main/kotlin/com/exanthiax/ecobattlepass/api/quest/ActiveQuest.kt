package com.exanthiax.ecobattlepass.api.quest

/** A quest as placed in one category, with the tasks currently picked for it. */
interface ActiveQuest {
    /** The quest's id. */
    val id: String

    /** The id of the category the quest is in. */
    val categoryId: String

    /** The tasks currently picked for the quest. */
    val tasks: List<ActiveTask>
}

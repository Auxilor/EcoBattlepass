package com.exanthiax.ecobattlepass.api.quest

import com.exanthiax.ecobattlepass.api.pass.TierType

/** A quest as placed in one category, with the tasks currently picked for it. */
interface ActiveQuest {
    /** The quest's id. */
    val id: String

    /** The id of the category the quest is in. */
    val categoryId: String

    /** The category the quest is in. */
    val category: Category

    /** The track a player must be on to progress the quest. */
    val tier: TierType

    /** The tasks currently picked for the quest. */
    val tasks: List<ActiveTask>
}

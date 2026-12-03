package com.exanthiax.ecobattlepass.api.quest

/** A task as picked for one quest in one category. */
interface ActiveTask {
    /** The task's id. */
    val id: String

    /** The display name, unformatted. */
    val name: String

    /** The quest the task was picked for. */
    val quest: ActiveQuest

    /** The task XP needed to complete it. */
    val requiredXp: Double
}

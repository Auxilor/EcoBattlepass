package com.exanthiax.ecobattlepass.api.quest

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import java.time.LocalDateTime

/** A set of quests in a battle pass, open for a time. */
interface Category {
    /** The category's id. */
    val id: String

    /** The display name, unformatted. */
    val name: String

    /** The battle pass the category belongs to. */
    val battlepass: BattlePass

    /** The quests in the category. */
    val quests: List<ActiveQuest>

    /** True while the category is open. */
    val isActive: Boolean

    /** When the category opens. */
    val startDate: LocalDateTime

    /** When the category closes, or null if it never does. */
    val endDate: LocalDateTime?
}

package com.exanthiax.ecobattlepass.api.quest

import com.exanthiax.ecobattlepass.api.pass.BattlePass
import java.time.LocalDateTime

/** A set of quests in a battle pass, open for a time. */
interface Category {
    val id: String

    /** The display name, unformatted. */
    val name: String

    val battlepass: BattlePass

    val quests: List<ActiveQuest>

    /** True while the category is open. */
    val isActive: Boolean

    val startDate: LocalDateTime

    /** When the category closes, or null if it never does. */
    val endDate: LocalDateTime?
}

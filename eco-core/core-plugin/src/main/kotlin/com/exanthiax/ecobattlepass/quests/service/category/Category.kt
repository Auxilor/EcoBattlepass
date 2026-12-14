package com.exanthiax.ecobattlepass.quests.service.category

import com.exanthiax.ecobattlepass.api.quest.Category as CategoryApi
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.quests.model.CategorySchedule
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.data.PersistentDataKey
import java.time.LocalDateTime

/** One loaded category config: a set of quests in a battle pass, open for a time. */
class Category(
    override val id: String,
    val pass: BattlePass,
    val display: CategoryDisplay,
    val schedule: CategorySchedule,
    /** The reset intervals passed at the last reset, on the server profile. */
    val lastResetKey: PersistentDataKey<Int>,
    questFactory: (Category) -> List<ActiveQuest>
) : CategoryApi, KRegistrable {
    override val quests: List<ActiveQuest> = questFactory(this)

    override val name: String
        get() = display.name

    override val battlepass: BattlePass
        get() = pass

    override val startDate: LocalDateTime
        get() = schedule.start

    override val endDate: LocalDateTime?
        get() = schedule.end

    override val isActive: Boolean
        get() = pass.isActive && schedule.isOpen(LocalDateTime.now())

    /** When the category opens: its own start, or its pass's start if that is later. */
    val unlockDate: LocalDateTime
        get() = maxOf(a = pass.startDate, b = schedule.start)

    /** If the category has not opened yet. */
    val isLocked: Boolean
        get() = !isActive && LocalDateTime.now().isBefore(unlockDate)

    /** If the category's tasks were bound as active at the last binding update. */
    @Volatile
    var consideredActive: Boolean = isActive

    override fun equals(other: Any?): Boolean = other is Category && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Category(id='$id')"
}

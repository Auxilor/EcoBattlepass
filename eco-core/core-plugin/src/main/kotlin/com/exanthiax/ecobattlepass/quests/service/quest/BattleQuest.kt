package com.exanthiax.ecobattlepass.quests.service.quest

import com.exanthiax.ecobattlepass.passes.model.TierType
import wiki.ecohub.core.registry.KRegistrable

/** One loaded quest config. */
class BattleQuest(
    override val id: String,
    /** The track a player must be on to progress the quest. */
    val tier: TierType,
    val display: QuestDisplay,
    /** The battle pass XP given for completing the quest. */
    val points: Int,
    /** How many of [entries] are picked for each category the quest is in. */
    val taskAmount: Int,
    val entries: List<QuestTaskEntry>
) : KRegistrable {
    override fun equals(other: Any?): Boolean = other is BattleQuest && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "BattleQuest(id='$id')"
}

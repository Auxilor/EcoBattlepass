package com.exanthiax.ecobattlepass.quests.service.task

import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.counter.Counter

/** One loaded task config. */
class BattleTask(
    override val id: String,
    /** The XP gain methods; each active task binds its own copies. */
    val counters: List<Counter>,
    /** The configured name, unformatted. */
    val name: String,
    /** The configured lore, unformatted. */
    val lore: List<String>,
    val item: TestableItem
) : KRegistrable {
    override fun equals(other: Any?): Boolean = other is BattleTask && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "BattleTask(id='$id')"
}

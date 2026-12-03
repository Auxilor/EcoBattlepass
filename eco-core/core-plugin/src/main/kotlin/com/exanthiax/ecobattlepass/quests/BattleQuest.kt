package com.exanthiax.ecobattlepass.quests

import com.exanthiax.ecobattlepass.tasks.ActiveBattleTask
import com.exanthiax.ecobattlepass.tiers.TierType
import com.exanthiax.ecobattlepass.tiers.Tiered
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.Registrable

class BattleQuest(private val _id: String, val config: Config) : Registrable, Tiered {
    val id: String
        get() = _id

    override fun getID(): String {
        return _id
    }

    override val tier: TierType = TierType.entries.first {
        it.name.equals(config.getString("battlepass-tier"), true)
    }

    val itemString = config.getString("display.item")

    val displayName = if (config.has("display.name")) config.getString("display.name") else config.getString("display.display-name")

    val displayLore = config.getStrings("display.description")

    val tierPoints = config.getInt("battlepass-points")

    val taskAmount = config.getInt("task-amount")

    val tasks = config.getSubsections("tasks").mapNotNull {
        PreparedBattleTask(
            it
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BattleQuest) return false
        return _id == other._id
    }

    override fun hashCode(): Int = _id.hashCode()

    override fun toString(): String = "BattleQuest(id='$_id')"
}

data class PreparedBattleTask(val config: Config) {
    fun toActiveBattleTask(quest: ActiveBattleQuest): ActiveBattleTask {
        return ActiveBattleTask(config, quest)
    }
}
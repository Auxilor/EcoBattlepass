package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.api.pass.BattlePass as BattlePassApi
import com.exanthiax.ecobattlepass.core.persistence.PassKeys
import com.exanthiax.ecobattlepass.passes.model.PassSchedule
import wiki.ecohub.core.registry.KRegistrable
import java.time.LocalDateTime

/** One loaded battle pass config. */
class BattlePass(
    override val id: String,
    override val name: String,
    val access: PassAccess,
    val schedule: PassSchedule,
    val levels: PassLevels,
    val keys: PassKeys
) : BattlePassApi, KRegistrable {
    override val isActive: Boolean
        get() = schedule.isActive(LocalDateTime.now())

    override val startDate: LocalDateTime
        get() = schedule.start

    override val endDate: LocalDateTime
        get() = schedule.end

    override val command: String
        get() = access.command

    override val premiumPermission: String
        get() = access.premiumPermission

    override val maxTier: Int
        get() = levels.curve.maxLevel

    override val tiers: List<BattlePassTier>
        get() = levels.tiers

    override fun getTier(number: Int): BattlePassTier? =
        tiers.firstOrNull { it.number == number } ?: tiers.firstOrNull { it.number >= number }

    override fun equals(other: Any?): Boolean = other is BattlePass && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "BattlePass(id='$id')"
}

package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.api.pass.BattlePass as BattlePassApi
import com.exanthiax.ecobattlepass.api.pass.BattlePassesManager
import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry

/** Battle pass lookups. */
class BattlePassService(private val passes: ConfigDrivenRegistry<BattlePass>) : BattlePassesManager {
    override fun getPasses(): Collection<BattlePass> = passes.all()

    override fun getPass(id: String): BattlePass? = passes.find(id)

    /** The loaded pass with the id of [pass], which the API may hand back from an earlier load. */
    fun loaded(pass: BattlePassApi): BattlePass =
        requireNotNull(getPass(pass.id)) { "Battle pass ${pass.id} is not loaded" }
}

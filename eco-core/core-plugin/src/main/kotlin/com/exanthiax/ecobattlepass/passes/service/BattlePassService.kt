package com.exanthiax.ecobattlepass.passes.service

import com.exanthiax.ecobattlepass.api.pass.BattlePassesManager
import com.exanthiax.ecobattlepass.core.registry.ConfigDrivenRegistry

/** Battle pass lookups. */
class BattlePassService(private val passes: ConfigDrivenRegistry<BattlePass>) : BattlePassesManager {
    override fun getPasses(): Collection<BattlePass> = passes.all()

    override fun getPass(id: String): BattlePass? = passes.find(id)
}

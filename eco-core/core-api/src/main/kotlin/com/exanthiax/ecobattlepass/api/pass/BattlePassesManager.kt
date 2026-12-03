package com.exanthiax.ecobattlepass.api.pass

interface BattlePassesManager {
    fun getPasses(): Collection<BattlePass>

    fun getPass(id: String): BattlePass?
}

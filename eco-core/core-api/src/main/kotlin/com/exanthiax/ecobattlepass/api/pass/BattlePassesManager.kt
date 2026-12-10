package com.exanthiax.ecobattlepass.api.pass

/** Looks up battle passes. */
interface BattlePassesManager {
    /**
     * Get every battle pass.
     *
     * @return The passes.
     */
    fun getPasses(): Collection<BattlePass>

    /**
     * Get a battle pass by id.
     *
     * @param id The id.
     * @return The pass, or null if there is none.
     */
    fun getPass(id: String): BattlePass?
}

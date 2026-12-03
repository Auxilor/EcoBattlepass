package com.exanthiax.ecobattlepass.api

import com.exanthiax.ecobattlepass.api.pass.BattlePassesManager
import org.bukkit.Bukkit

interface EcoBattlePassApi {
    /** Every battle pass. */
    val passes: BattlePassesManager

    companion object {
        @JvmStatic
        fun get(): EcoBattlePassApi =
            Bukkit.getServicesManager().load(EcoBattlePassApi::class.java) ?: error("EcoBattlePass is not enabled")
    }
}

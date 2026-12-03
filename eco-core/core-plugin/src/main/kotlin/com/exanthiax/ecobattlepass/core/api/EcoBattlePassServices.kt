package com.exanthiax.ecobattlepass.core.api

import com.exanthiax.ecobattlepass.api.EcoBattlePassApi
import com.exanthiax.ecobattlepass.api.pass.BattlePassesManager

/** The API, as registered with the services manager. */
class EcoBattlePassServices(
    override val passes: BattlePassesManager
) : EcoBattlePassApi

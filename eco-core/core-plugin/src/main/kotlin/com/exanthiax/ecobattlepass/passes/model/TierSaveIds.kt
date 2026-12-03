package com.exanthiax.ecobattlepass.passes.model

/** The entries a claimed tier leaves in a player's received tiers list. */
data class TierSaveIds(val number: Int) {
    val full = "bptier_$number"
    val free = "bptier_${number}_free"
    val premium = "bptier_${number}_premium"
}

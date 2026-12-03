package com.exanthiax.ecobattlepass.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** What a player has in one battle pass. */
class PassKeys(
    val tier: PersistentDataKey<Int>,
    val xp: PersistentDataKey<Double>,
    val receivedTiers: PersistentDataKey<List<String>>,
    val premium: PersistentDataKey<Boolean>
)

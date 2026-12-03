package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.display.PassText
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import wiki.ecohub.core.plugin.EcoPlugin

/** What the tier menus read and act through. */
class TierMenuContext(
    val plugin: EcoPlugin,
    val store: PassProgressStore,
    val claims: ClaimService,
    val premium: PremiumService,
    val text: PassText,
    val lore: TierLore
)

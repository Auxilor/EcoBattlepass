package wiki.ecohub.ecobattlepass.passes.ui

import wiki.ecohub.ecobattlepass.display.PassText
import wiki.ecohub.ecobattlepass.passes.service.PremiumService
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimService
import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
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

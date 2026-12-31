package wiki.ecohub.ecobattlepass.passes.service

import wiki.ecohub.ecobattlepass.api.pass.BattlePass as BattlePassApi
import wiki.ecohub.ecobattlepass.api.pass.BattlePassesManager
import wiki.ecohub.ecobattlepass.core.registry.ConfigDrivenRegistry

/** Battle pass lookups. */
class BattlePassService(private val passes: ConfigDrivenRegistry<BattlePass>) : BattlePassesManager {
    override fun getPasses(): Collection<BattlePass> = passes.all()

    override fun getPass(id: String): BattlePass? = passes.find(id)

    /** The loaded pass with the id of [pass], which the API may hand back from an earlier load. */
    fun loaded(pass: BattlePassApi): BattlePass =
        requireNotNull(getPass(pass.id)) { "Battle pass ${pass.id} is not loaded" }
}

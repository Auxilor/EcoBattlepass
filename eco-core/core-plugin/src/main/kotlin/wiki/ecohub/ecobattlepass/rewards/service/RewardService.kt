package wiki.ecohub.ecobattlepass.rewards.service

import org.bukkit.entity.Player
import wiki.ecohub.ecobattlepass.api.event.PlayerPostRewardEvent
import wiki.ecohub.ecobattlepass.api.event.PlayerPreRewardEvent
import wiki.ecohub.ecobattlepass.api.reward.Reward as RewardApi
import wiki.ecohub.ecobattlepass.api.reward.RewardsManager
import wiki.ecohub.ecobattlepass.core.event.EventDispatcher
import wiki.ecohub.ecobattlepass.core.registry.ConfigDrivenRegistry
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.progression.level.LevelUpDispatcher
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.trigger.TriggerBlank
import wiki.ecohub.rules.trigger.TriggerData

/** Reward lookups, and giving a reward to a player. */
class RewardService(
    private val rewards: ConfigDrivenRegistry<Reward>,
    private val events: EventDispatcher
) : RewardsManager {
    override fun getRewards(): Collection<Reward> = rewards.all()

    override fun getReward(id: String): Reward? = rewards.find(id)

    /** @return False if [PlayerPreRewardEvent] was cancelled and nothing was given. */
    override fun grant(player: Player, reward: RewardApi): Boolean =
        grant(player, reward) { chain, data -> chain.trigger(player.toDispatcher(), data) }

    /**
     * Gives [reward] for reaching [tier], which its effects can use as `%level%`.
     *
     * @return False if [PlayerPreRewardEvent] was cancelled and nothing was given.
     */
    fun grant(player: Player, reward: RewardApi, tier: Int): Boolean = grant(player, reward) { chain, data ->
        LevelUpDispatcher.dispatch(player.toDispatcher(), TriggerBlank, chain, tier, data)
    }

    private fun grant(player: Player, reward: RewardApi, trigger: (Chain, TriggerData) -> Unit): Boolean {
        val loaded = requireNotNull(getReward(reward.id)) { "Reward ${reward.id} is not loaded" }

        if (!events.dispatch(PlayerPreRewardEvent(player, loaded))) {
            return false
        }

        loaded.effects?.let { chain ->
            trigger(
                chain,
                TriggerData(
                    player = player,
                    dispatcher = player.toDispatcher(),
                    value = 1.0,
                    text = loaded.id
                )
            )
        }

        events.dispatch(PlayerPostRewardEvent(player, loaded))

        return true
    }
}

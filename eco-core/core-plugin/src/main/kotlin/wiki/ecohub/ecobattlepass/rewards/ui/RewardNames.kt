package wiki.ecohub.ecobattlepass.rewards.ui

import wiki.ecohub.ecobattlepass.rewards.service.Reward
import org.bukkit.entity.Player
import wiki.ecohub.ui.text.formatEco

/** The reward's name as [player] sees it. */
fun Reward.displayNameFor(player: Player): String = displayName.formatEco(player, true)

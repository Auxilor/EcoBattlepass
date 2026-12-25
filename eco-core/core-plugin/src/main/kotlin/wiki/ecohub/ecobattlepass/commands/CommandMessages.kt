package wiki.ecohub.ecobattlepass.commands

import wiki.ecohub.ecobattlepass.core.text.replaceEach
import wiki.ecohub.ecobattlepass.display.CategoryText
import wiki.ecohub.ecobattlepass.display.PassText
import wiki.ecohub.ecobattlepass.display.TaskText
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.quests.service.task.ActiveTask
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString

/** The commands' lang.yml messages, their placeholders, and their usage lines. */
class CommandMessages(
    private val plugin: EcoPlugin,
    private val passText: PassText,
    private val categoryText: CategoryText,
    private val taskText: TaskText
) {
    fun message(key: String): String = plugin.langYml.getMessage(key)

    /** The lang.yml message [key] about [players], naming the player or saying it is all of them. */
    fun message(key: String, players: List<Player>): String =
        message(key).replace(oldValue = "%playername%", newValue = displayName(players))

    /** Sends the lang.yml message [key] with `%tier%` or `%count%` set to [value]. */
    fun sendCounted(sender: CommandSender, key: String, placeholder: String, value: Int) {
        sender.sendMessage(message(key).replace(oldValue = "%$placeholder%", newValue = value.toString()))
    }

    /** Fills the pass, player and amount placeholders into [message], and the task's when there is one. */
    fun format(message: String, player: Player, amount: Number, pass: BattlePass, task: ActiveTask? = null): String {
        val withTask = if (task == null) {
            message
        } else {
            categoryText.render(taskText.render(message, task, player), task.quest.category, player)
        }

        val result = passText.render(withTask, pass, player)
            .replaceEach(
                "%pass_id%" to pass.id,
                "%playername%" to player.name,
                "%pass%" to pass.name,
                "%amount%" to if (amount is Double) amount.toNiceString() else amount.toString()
            )

        return if (task == null) result else result.replace(oldValue = "%task%", newValue = task.definition.name)
    }

    fun sendGiveUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /ecobattlepass give <xp|tiers|taskxp> <player|all> <pass> [args...]")
    }

    fun sendSetPremiumUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /ecobattlepass setpremium <player> <pass> [true|false] [silent]")
    }

    fun sendQuestsUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /ecobattlepass quests [pass] [category]")
    }

    fun sendCompleteTaskUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /ecobattlepass complete_task <player|all> <pass> <category> <quest> <task>")
    }

    fun sendTiersUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /ecobattlepass tiers <pass>")
    }

    fun sendResetUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /ecobattlepass reset <pass|task> <player|all> <pass> [category] [quest] [task]")
    }

    fun sendPassUsage(sender: CommandSender) {
        sender.sendMessage("§cUsage: /<pass> [tiers|quests <category>|claim <tier|all> [free|premium]]")
    }
}

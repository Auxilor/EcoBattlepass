package com.exanthiax.ecobattlepass.battlepass

import com.exanthiax.ecobattlepass.api.getPassExp
import com.exanthiax.ecobattlepass.api.getTier
import com.exanthiax.ecobattlepass.api.hasReceivedTier
import com.exanthiax.ecobattlepass.api.hasPremium
import com.exanthiax.ecobattlepass.categories.Categories
import com.exanthiax.ecobattlepass.categories.Category
import com.exanthiax.ecobattlepass.commands.dynamic.DynamicPassCommand
import com.exanthiax.ecobattlepass.gui.BattleTiersGUI
import com.exanthiax.ecobattlepass.gui.components.EmptyDisplayMode
import com.exanthiax.ecobattlepass.plugin
import com.exanthiax.ecobattlepass.quests.ActiveBattleQuest
import com.exanthiax.ecobattlepass.tiers.BPTier
import com.exanthiax.ecobattlepass.utils.InternalPlaceholders
import com.exanthiax.ecobattlepass.utils.ReceivedTierState
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.data.PlayerProfile
import com.willfp.eco.core.data.Profile
import com.willfp.eco.core.data.forEachSavedProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.data.profile
import com.willfp.eco.core.progression.LevelCurve
import com.willfp.eco.core.progression.LevelCurves
import com.willfp.eco.core.progression.LevelProgression
import com.willfp.eco.core.registry.Registrable
import com.willfp.eco.util.evaluateExpression
import com.willfp.eco.util.toNiceString
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap

class BattlePass(private val _id: String, val config: Config) : Registrable {
    init {
        InternalPlaceholders.BattlePassPlaceholders.register(this)
    }

    val tierKey = PersistentDataKey(
        plugin.createNamespacedKey("bp_tier_$_id"),
        PersistentDataKeyType.INT, 0
    )

    val passExpKey = PersistentDataKey(
        plugin.createNamespacedKey("bp_pass_exp_$_id"),
        PersistentDataKeyType.DOUBLE, 0.0
    )

    val receivedTiersKey = PersistentDataKey(
        plugin.createNamespacedKey("bp_tiers_received_$_id"),
        PersistentDataKeyType.STRING_LIST, emptyList()
    )

    val premiumKey = PersistentDataKey(
        plugin.createNamespacedKey("bp_premium_$_id"),
        PersistentDataKeyType.BOOLEAN, false
    )

    override fun getID(): String {
        return this._id
    }

    val name = config.getFormattedString("name")

    val premiumPerm = config.getFormattedString("battlepass.premium-permission")

    val openCommand = DynamicPassCommand(this, config.getString("battlepass.command")).apply {
        this.register()
    }

    val isActive: Boolean
        get() = LocalDateTime.now().isAfter(startDate) && LocalDateTime.now().isBefore(endDate)

    val startDate: LocalDateTime = run {
        val dateTimeString = config.getString("battlepass.battlepass-start")
        val pattern = plugin.configYml.getString("date-format")
        val formatter = DateTimeFormatter.ofPattern(pattern)
        LocalDateTime.parse(dateTimeString, formatter)
    }

    val endDate: LocalDateTime = run {
        val dateTimeString = config.getString("battlepass.battlepass-end")
        val pattern = plugin.configYml.getString("date-format")
        val formatter = DateTimeFormatter.ofPattern(pattern)
        LocalDateTime.parse(dateTimeString, formatter)
    }

    // Declared before `tiers` below, which reads `maxLevel` during its own construction.
    private val parsedCurve = LevelCurves.parse(
        config.getStringOrNull("battlepass.xp-formula"),
        config.getDoublesOrNull("battlepass.xp-requirements"),
        config.getIntOrNull("battlepass.max-tier"),
        // Tiers start at 0 and there is no free tier. Confirmed against Task 0 recording.
        startLevel = 0,
        freeFirstLevel = false
    ) { expression, level ->
        evaluateExpression(expression.replace("%level%", level.toString()))
    }

    val curve: LevelCurve = parsedCurve.curve

    val maxLevel: Int
        get() = curve.maxLevel

    init {
        // Logged once at load, not per XP gain: a broken formula recurs on every grant.
        for (problem in parsedCurve.problems) {
            plugin.logger.warning("Battle pass $_id: ${problem.path} - ${problem.message}")
        }
    }

    private val brokenCurveLevelsWarned: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    /** Warn about an unusable curve requirement once per pass per level, not once per grant. */
    fun warnBrokenCurveOnce(level: Int) {
        if (brokenCurveLevelsWarned.add(level)) {
            plugin.logger.warning(
                "Battle pass $_id: the xp requirement for tier $level is not usable - " +
                        "progression will stop there until the config is fixed"
            )
        }
    }

    fun getExpForLevel(level: Int): Double = curve.xpToReach(level)

    val tiers = config.getSubsections("tiers").map { BPTier(it, this) }.toMutableList().apply {
        val registeredTiers = this.map { tier -> tier.number }

        for (i in (1..maxLevel).subtract(registeredTiers.toSet())) {
            this.add(
                BPTier(i, this@BattlePass)
            )
        }

        this.sortBy { tier -> tier.number }

        plugin.logger.info(
            "Registered ${this.size} tiers (${this.filter { it.transient }.size} transient)" +
                    " for pass ${this@BattlePass.name}"
        )
    }

    val categories: List<Category>
        get() = Categories.values().filter { it.battlepass == this }
            .sortedWith(compareBy<Category> { it.config.getInt("priority") }.thenBy { it.id })

    fun getProgress(player: Player): Double = LevelProgression.progressFraction(
        player.getPassExp(this),
        curve.xpToReach(player.getTier(this) + 1),
        player.getTier(this) >= maxLevel
    )

    fun getFormattedProgress(player: Player): String {
        return (getProgress(player) * 100.0).toNiceString()
    }

    fun getFormattedRequired(player: Player): String {
        return getFormattedExpForLevel(player.getTier(this) + 1)
    }

    fun getFormattedExpForLevel(level: Int): String {
        val required = getExpForLevel(level)
        return if (required.isInfinite()) {
            plugin.langYml.getFormattedString("infinity")
        } else {
            required.toNiceString()
        }
    }

    fun getClaimable(player: Player): Int {
        return tiers.count { tier ->
            isClaimableInGui(tier) && player.getTier(this) >= tier.number &&
                when (player.hasReceivedTier(this, tier.number)) {
                    ReceivedTierState.RECEIVED -> false
                    ReceivedTierState.RECEIVED_FREE -> player.hasPremium(this)
                    ReceivedTierState.RECEIVED_PREMIUM -> true
                    ReceivedTierState.NOT_RECEIVED -> true
                }
        }
    }

    private fun isClaimableInGui(tier: BPTier): Boolean =
        tier.rewards.isNotEmpty() || BattleTiersGUI.emptyDisplayMode == EmptyDisplayMode.NORMAL

    fun getClaimableTiers(player: Player): List<BPTier> {
        return tiers.filter {
            player.getTier(this) >= it.number &&
                    player.hasReceivedTier(this, it.number) != ReceivedTierState.RECEIVED
        }
    }

    fun resetAll() {
        forEachSavedProfile(plugin) { uuid ->
            reset(PlayerProfile.load(uuid))
        }
    }

    fun reset(player: OfflinePlayer) {
        reset(player.profile)
    }

    fun reset(profile: Profile) {
        for (category in categories) {
            for (quest in category.quests) {
                quest.reset(profile)
            }
        }

        writeToProfile(profile, tierKey)
        writeToProfile(profile, passExpKey)
        writeToProfile(profile, receivedTiersKey)
    }

    fun getTier(level: Int): BPTier? {
        val exact = tiers.firstOrNull {
            it.number == level
        }

        return exact ?: tiers.firstOrNull { it.number >= level }
    }

    fun getActiveQuest(id: String): ActiveBattleQuest? {
        for (category in categories) {
            category.quests.forEach { quest ->
                if (quest.parent.id.equals(id, true)) return quest
            }
        }

        return null
    }

    private fun <T : Any> writeToProfile(profile: Profile, key: PersistentDataKey<T>) {
        profile.write(key, key.defaultValue)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BattlePass) return false
        return _id == other._id
    }

    override fun hashCode(): Int = _id.hashCode()

    override fun toString(): String = "BattlePass(id='$_id')"
}

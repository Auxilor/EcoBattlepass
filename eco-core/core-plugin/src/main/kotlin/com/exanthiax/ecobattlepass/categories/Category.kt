package com.exanthiax.ecobattlepass.categories

import com.exanthiax.ecobattlepass.api.hasCompletedQuest
import com.exanthiax.ecobattlepass.battlepass.BattlePass
import com.exanthiax.ecobattlepass.battlepass.BattlePasses
import com.exanthiax.ecobattlepass.plugin
import com.exanthiax.ecobattlepass.quests.ActiveBattleQuest
import com.exanthiax.ecobattlepass.utils.InternalPlaceholders
import com.exanthiax.ecobattlepass.utils.msToString
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.data.PlayerProfile
import com.willfp.eco.core.data.ServerProfile
import com.willfp.eco.core.data.forEachSavedProfile
import com.willfp.eco.core.data.keys.PersistentDataKey
import com.willfp.eco.core.data.keys.PersistentDataKeyType
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.builder.ItemStackBuilder
import com.willfp.eco.core.registry.Registrable
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.time.Duration
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.min

class Category(private val _id: String, val config: Config) : Registrable {
    init {
        InternalPlaceholders.CategoryPlaceholders.register(this)
    }

    override fun getID(): String = _id

    val battlepass: BattlePass
        get() = BattlePasses.getByID(config.getString("battlepass"))!!

    val name = config.getString("name")
    val title = config.getString("gui-title")
    val itemString = config.getString("item")
    val unformattedLore = config.getStrings("lore")
    val lockedItemString = config.getStringOrNull("locked.item") ?: itemString
    val lockedName = config.getStringOrNull("locked.name") ?: name
    val lockedLore = if (config.has("locked.lore")) config.getStrings("locked.lore") else unformattedLore

    val startDate: LocalDateTime = run {
        val dateTimeString = config.getString("start-date")
        val pattern = plugin.configYml.getString("date-format")
        val formatter = DateTimeFormatter.ofPattern(pattern)
        LocalDateTime.parse(dateTimeString, formatter)
    }

    val quests = config.getSubsections("quests").map { ActiveBattleQuest(it, this) }

    val endDate = run {
        val duration = config.getInt("duration")
        if (duration <= 0) return@run null
        startDate.plusMinutes(duration.toLong())
    }

    val resetTimer = config.getInt("reset-time").toLong() * 60000L

    private val lastResetIntervalKey = PersistentDataKey(
        plugin.createNamespacedKey("${_id}_last_reset_interval"),
        PersistentDataKeyType.INT, 0
    )

    val isActive: Boolean
        get() = this.battlepass.isActive && LocalDateTime.now().isAfter(startDate) &&
                (endDate == null || LocalDateTime.now().isBefore(endDate))

    val unlockDate: LocalDateTime
        get() = if (battlepass.startDate.isAfter(startDate)) battlepass.startDate else startDate

    val isLocked: Boolean
        get() = !isActive && LocalDateTime.now().isBefore(unlockDate)

    fun getCompleted(player: Player): Int = this.quests.count { player.hasCompletedQuest(it) }

    fun getNextResetDate(): LocalDateTime? {
        if (resetTimer <= 0) return null
        return startDate.plus(Duration.ofMillis((elapsedIntervals() + 1) * resetTimer))
    }

    private fun elapsedIntervals(): Long {
        val elapsed = Duration.between(startDate, LocalDateTime.now()).toMillis()
        return if (elapsed <= 0) 0 else elapsed / resetTimer
    }

    fun getDisplayItem(player: Player): ItemStack {
        val locked = isLocked
        val placeholders = InternalPlaceholders.CategoryPlaceholders
        val resolvedItem = placeholders.replace(if (locked) lockedItemString else itemString, this, player)
        return ItemStackBuilder(Items.lookup(resolvedItem).item.clone())
            .setDisplayName(placeholders.replace(if (locked) lockedName else name, this, player))
            .addLoreLines(placeholders.replaceAll(if (locked) lockedLore else unformattedLore, this, player))
            .build()
    }

    fun getDisplayableMs(): Long {
        return if (this.isActive) {
            if (resetTimer > 0) {
                val nextDate = min(
                    getNextResetDate()!!.toInstant(OffsetDateTime.now().offset).toEpochMilli(),
                    endDate?.toInstant(OffsetDateTime.now().offset)?.toEpochMilli() ?: Long.MAX_VALUE
                )
                nextDate - System.currentTimeMillis()
            } else {
                val nextDate = endDate?.toInstant(OffsetDateTime.now().offset)?.toEpochMilli() ?: Long.MAX_VALUE
                nextDate - System.currentTimeMillis()
            }
        } else {
            val nextDate = unlockDate.toInstant(OffsetDateTime.now().offset).toEpochMilli()
            nextDate - System.currentTimeMillis()
        }
    }

    fun getDisplayableTime(): String =
        if (getDisplayableStatusKey() == "none") plugin.langYml.getFormattedString("infinity")
        else msToString(getDisplayableMs())

    fun getDisplayableTimer(): String {
        val key = getDisplayableStatusKey()
        return (plugin.configYml.getStringOrNull("categories-gui.timer-format.$key")
            ?: plugin.configYml.getString("quests-icon.timer-format.$key"))
            .replace(oldValue = "%time%", newValue = getDisplayableTime())
    }

    fun getDisplayableStatusKey(): String {
        return if (this.isActive) {
            val resetDate = getNextResetDate()
            if (resetDate != null && (endDate == null || resetDate.isBefore(endDate))) "reset"
            else if (endDate != null) "end"
            else "none"
        } else "start"
    }

    fun isToReset(): Boolean {
        if (resetTimer <= 0) return false
        return elapsedIntervals() > ServerProfile.load().read(lastResetIntervalKey)
    }

    fun reset() {
        ServerProfile.load().write(lastResetIntervalKey, elapsedIntervals().toInt())

        for (quest in this.quests) {
            quest.regenerate()
        }

        forEachSavedProfile(plugin) { uuid ->
            val profile = PlayerProfile.load(uuid)
            for (quest in this.quests) {
                quest.reset(profile)
            }
        }
    }

    @Volatile
    var consideredActive: Boolean = isActive

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Category) return false
        return _id == other._id
    }

    override fun hashCode(): Int = _id.hashCode()

    override fun toString(): String = "Category(id='$_id')"
}

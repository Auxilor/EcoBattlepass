package com.exanthiax.ecobattlepass.display

import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.quests.service.category.Category
import org.bukkit.entity.Player

/** Opens the plugin's menus, so menus and commands can open each other without holding each other. */
interface MenuNavigation {
    fun openPass(player: Player, pass: BattlePass)

    fun openTiers(player: Player, pass: BattlePass, backButton: Boolean)

    fun openCategories(player: Player, pass: BattlePass, backButton: Boolean)

    fun openQuests(player: Player, category: Category, backButton: Boolean)
}

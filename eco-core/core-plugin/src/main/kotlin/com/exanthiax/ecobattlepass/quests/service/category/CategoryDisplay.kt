package com.exanthiax.ecobattlepass.quests.service.category

/**
 * A category's configured display, unformatted. [priority] orders categories and numbers season weeks.
 * The locked item, name and lore show before the category unlocks.
 */
class CategoryDisplay(
    val name: String,
    val title: String,
    val item: String,
    val lore: List<String>,
    val priority: Int,
    val lockedItem: String = item,
    val lockedName: String = name,
    val lockedLore: List<String> = lore
)

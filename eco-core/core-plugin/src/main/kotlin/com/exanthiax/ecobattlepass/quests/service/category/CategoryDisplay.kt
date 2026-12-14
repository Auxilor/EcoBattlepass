package com.exanthiax.ecobattlepass.quests.service.category

/**
 * A category's configured display, unformatted. [priority] orders categories and numbers season weeks.
 * [locked] shows before the category unlocks.
 */
class CategoryDisplay(
    val name: String,
    val title: String,
    val item: String,
    val lore: List<String>,
    val priority: Int,
    val locked: LockedCategoryDisplay = LockedCategoryDisplay(item, name, lore)
)

/** The item, name and lore a category shows before it unlocks. */
class LockedCategoryDisplay(
    val item: String,
    val name: String,
    val lore: List<String>
)

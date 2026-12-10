package com.exanthiax.ecobattlepass.api.quest

import com.exanthiax.ecobattlepass.api.pass.BattlePass

/** Looks up quest categories. */
interface CategoriesManager {
    /**
     * Get every category.
     *
     * @return The categories.
     */
    fun getCategories(): Collection<Category>

    /**
     * Get a category by id.
     *
     * @param id The id.
     * @return The category, or null if there is none.
     */
    fun getCategory(id: String): Category?

    /** The categories of [pass], in display order. */
    fun getCategories(pass: BattlePass): List<Category>
}

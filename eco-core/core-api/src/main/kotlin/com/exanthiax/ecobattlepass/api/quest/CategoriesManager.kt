package com.exanthiax.ecobattlepass.api.quest

import com.exanthiax.ecobattlepass.api.pass.BattlePass

interface CategoriesManager {
    fun getCategories(): Collection<Category>

    fun getCategory(id: String): Category?

    /** The categories of [pass], in display order. */
    fun getCategories(pass: BattlePass): List<Category>
}

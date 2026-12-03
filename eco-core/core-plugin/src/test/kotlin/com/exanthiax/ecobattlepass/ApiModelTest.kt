package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.api.pass.BattlePass as BattlePassApi
import com.exanthiax.ecobattlepass.api.quest.Category as CategoryApi
import com.exanthiax.ecobattlepass.passes.model.PassSchedule
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.PassAccess
import com.exanthiax.ecobattlepass.quests.model.CategorySchedule
import com.exanthiax.ecobattlepass.quests.service.category.Category
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class ApiModelTest {
    private val start = LocalDateTime.of(2026, 6, 1, 0, 0)
    private val end = LocalDateTime.of(2026, 9, 1, 0, 0)
    private val pass: BattlePassApi = BattlePass(
        id = "summer",
        name = "Summer",
        access = PassAccess(premiumPermission = "ecobattlepass.premium.summer", command = "summer"),
        schedule = PassSchedule(start = start, end = end),
        levels = mockk(),
        keys = mockk()
    )

    @Test
    fun `pass dates are its season`() {
        assertEquals(start, pass.startDate)
        assertEquals(end, pass.endDate)
    }

    @Test
    fun `pass access exposed`() {
        assertEquals("summer", pass.command)
        assertEquals("ecobattlepass.premium.summer", pass.premiumPermission)
    }

    @Test
    fun `category dates exposed`() {
        val category: CategoryApi = Category(
            id = "daily",
            pass = pass as BattlePass,
            display = mockk(),
            schedule = CategorySchedule(start = start, end = null, resetMillis = 0),
            lastResetKey = mockk()
        ) { emptyList() }

        assertEquals(start, category.startDate)
        assertNull(category.endDate)
    }
}

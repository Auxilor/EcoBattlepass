package wiki.ecohub.ecobattlepass

import wiki.ecohub.ecobattlepass.api.pass.BattlePass as BattlePassApi
import wiki.ecohub.ecobattlepass.api.quest.Category as CategoryApi
import wiki.ecohub.ecobattlepass.passes.model.PassSchedule
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.PassAccess
import wiki.ecohub.ecobattlepass.quests.model.CategorySchedule
import wiki.ecohub.ecobattlepass.quests.service.category.Category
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

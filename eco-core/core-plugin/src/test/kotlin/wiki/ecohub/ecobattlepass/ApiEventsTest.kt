package wiki.ecohub.ecobattlepass

import wiki.ecohub.ecobattlepass.api.event.CategoryResetEvent
import wiki.ecohub.ecobattlepass.api.event.PlayerTierClaimEvent
import wiki.ecohub.ecobattlepass.api.pass.BattlePassTier
import wiki.ecohub.ecobattlepass.api.pass.TierType
import wiki.ecohub.ecobattlepass.api.quest.Category
import wiki.ecohub.ecobattlepass.core.event.EventDispatcher
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.PremiumService
import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.plugin.Plugin
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ApiEventsTest {
    private val player = mockk<Player>(relaxed = true)
    private val pass = mockk<BattlePass> {
        every { access.premiumPermission } returns "ecobattlepass.premium.summer"
    }

    @Test
    fun `category reset is async`() {
        val category = mockk<Category>()

        val event = CategoryResetEvent(category)

        assertTrue(event.isAsynchronous)
        assertSame(category, event.category)
    }

    @Test
    fun `claim event keeps track`() {
        val tier = mockk<BattlePassTier>()

        val event = PlayerTierClaimEvent(player, pass, tier, TierType.FREE)

        assertEquals(TierType.FREE, event.track)
        assertSame(tier, event.tier)
        assertSame(pass, event.battlepass)
    }

    @Test
    fun `premium change fires event`() {
        val fired = mutableListOf<Event>()
        val events = EventDispatcher { fired.add(it) }
        val store = mockk<PassProgressStore>(relaxed = true)

        PremiumService(mockk<Plugin>(), store, events).setPremium(player, pass, true)

        verify { store.setPremiumFlag(player, pass, true) }
        assertEquals(1, fired.size)
    }
}

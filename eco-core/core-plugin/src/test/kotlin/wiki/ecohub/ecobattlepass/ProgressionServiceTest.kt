package wiki.ecohub.ecobattlepass

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.ecobattlepass.core.event.EventDispatcher
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.PassLevels
import wiki.ecohub.ecobattlepass.passes.service.progression.PassProgressStore
import wiki.ecohub.ecobattlepass.passes.service.progression.ProgressionService
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import java.util.logging.Logger

class ProgressionServiceTest {
    private val store = mockk<PassProgressStore>(relaxed = true)
    private val events = mockk<EventDispatcher> { every { dispatch(any()) } returns true }
    private val warnings = mockk<BrokenLevelWarnings>(relaxed = true)
    private val player = mockk<Player>()
    private val pass = mockk<BattlePass> {
        every { maxTier } returns 3
        every { levels } returns PassLevels(
            LevelCurve.Requirements(listOf(5.0, 0.0, 10.0), startLevel = 0),
            warnings,
            emptyList()
        )
    }
    private val service = ProgressionService(store, events, { 1.0 }, Logger.getAnonymousLogger())

    @Test
    fun `given tiers stop at the max`() {
        every { store.tier(player, pass) } returns 1

        assertTrue(service.giveTiers(player, pass, 10))

        verify { store.setTier(player, pass, 3) }
    }

    @Test
    fun `no tiers given at the max`() {
        every { store.tier(player, pass) } returns 3

        assertFalse(service.giveTiers(player, pass, 1))

        verify(exactly = 0) { events.dispatch(any()) }
    }

    @Test
    fun `warning names the broken tier`() {
        every { store.tier(player, pass) } returns 0

        service.giveExactXp(player, pass, 100.0)

        verify { warnings.warnOnce(2) }
    }
}

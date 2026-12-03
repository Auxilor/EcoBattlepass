package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.api.pass.BattlePass as BattlePassApi
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassService
import com.exanthiax.ecobattlepass.passes.service.PassProgressService
import com.exanthiax.ecobattlepass.passes.service.PassResetService
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import com.exanthiax.ecobattlepass.passes.service.progression.ProgressionService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PassProgressServiceTest {
    private val passes = mockk<BattlePassService>()
    private val store = mockk<PassProgressStore>()
    private val progression = mockk<ProgressionService>(relaxed = true)
    private val premium = mockk<PremiumService>(relaxed = true)
    private val resets = mockk<PassResetService>(relaxed = true)
    private val service = PassProgressService(passes, store, progression, premium, resets)
    private val player = mockk<Player>()
    private val loaded = mockk<BattlePass>()
    private val stale = mockk<BattlePassApi> { every { id } returns "summer" }

    init {
        every { passes.loaded(stale) } returns loaded
    }

    @Test
    fun `tier read from loaded pass`() {
        every { store.tier(player, loaded) } returns 7

        assertEquals(7, service.getTier(player, stale))
    }

    @Test
    fun `xp read from loaded pass`() {
        every { store.currentXp(player, loaded) } returns 12.5
        every { progression.progress(player, loaded) } returns 0.25

        assertEquals(12.5, service.getXp(player, stale))
        assertEquals(0.25, service.getProgress(player, stale))
    }

    @Test
    fun `tiers given to loaded pass`() {
        every { progression.giveTiers(player, loaded, 2) } returns false

        assertFalse(service.giveTiers(player, stale, 2))
    }

    @Test
    fun `premium read from loaded pass`() {
        every { premium.hasPremium(player, loaded) } returns true

        assertTrue(service.hasPremium(player, stale))
    }

    @Test
    fun `xp given to loaded pass`() {
        service.giveXp(player, stale, 20.0, withMultipliers = false)

        verify { progression.giveXp(player, loaded, 20.0, false) }
    }

    @Test
    fun `set tier passes result on`() {
        every { progression.setTier(player, loaded, 4) } returns true

        assertTrue(service.setTier(player, stale, 4))
    }

    @Test
    fun `premium set on loaded pass`() {
        service.setPremium(player, stale, true)

        verify { premium.setPremium(player, loaded, true) }
    }

    @Test
    fun `reset uses loaded pass`() {
        service.reset(player, stale)

        verify { resets.reset(player, loaded) }
    }

    @Test
    fun `unloaded pass is rejected`() {
        val registry = mockk<BattlePassService>()
        every { registry.loaded(any()) } throws IllegalArgumentException("not loaded")
        val unloaded = PassProgressService(registry, store, progression, premium, resets)

        assertThrows(IllegalArgumentException::class.java) { unloaded.getTier(player, stale) }
    }
}

package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.api.event.PlayerBPExpGainEvent
import com.exanthiax.ecobattlepass.api.event.PlayerTierLevelUpEvent
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.progression.BattlePassLevelUpEvent
import com.exanthiax.ecobattlepass.passes.service.progression.BattlePassXpGainEvent
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProgressionEventsTest {
    private val player = mockk<Player>()
    private val pass = mockk<BattlePass>()

    private fun xpGain() = BattlePassXpGainEvent(player = player, pass = pass, amount = 5.0, isMultiply = true)

    @Test
    fun `xp gain keeps its fields`() {
        val event = xpGain()

        assertTrue(event.isMultiply)
        assertSame(pass, event.battlepass)
        assertEquals(5.0, event.amount)
    }

    @Test
    fun `xp is the amount`() {
        val event = xpGain()

        event.xp = 8.0

        assertEquals(8.0, event.amount)
    }

    @Test
    fun `xp gain uses api handlers`() {
        assertSame(PlayerBPExpGainEvent.getHandlerList(), xpGain().handlers)
    }

    @Test
    fun `level up uses api handlers`() {
        val event = BattlePassLevelUpEvent(player, pass, 3)

        assertSame(PlayerTierLevelUpEvent.getHandlerList(), event.handlers)
        assertEquals(3, event.level)
    }
}

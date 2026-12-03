package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.passes.model.EmptyDisplayMode
import com.exanthiax.ecobattlepass.passes.model.LayoutMode
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.logging.Logger

class DisplayModesTest {
    private val logger = mockk<Logger>(relaxed = true)

    @Test
    fun `missing mode is normal`() {
        assertEquals(EmptyDisplayMode.NORMAL, EmptyDisplayMode.fromConfig(null, logger))
    }

    @Test
    fun `mode read ignoring case`() {
        assertEquals(EmptyDisplayMode.BEHIND_LEVEL, EmptyDisplayMode.fromConfig("Behind-Level", logger))
    }

    @Test
    fun `bad mode warns`() {
        assertEquals(EmptyDisplayMode.NORMAL, EmptyDisplayMode.fromConfig("sideways", logger))
        verify { logger.warning(any<String>()) }
    }

    @Test
    fun `hidden behind level`() {
        assertEquals("hidden", EmptyDisplayMode.HIDDEN_BEHIND_LEVEL.keyFor("locked", true))
        assertEquals("locked", EmptyDisplayMode.HIDDEN_BEHIND_LEVEL.keyFor("locked", false))
    }

    @Test
    fun `behind level is claimed`() {
        assertEquals("claimed", EmptyDisplayMode.BEHIND_LEVEL.keyFor("unlocked", true))
    }

    @Test
    fun `missing layout is combined`() {
        assertEquals(LayoutMode.COMBINED, LayoutMode.fromConfig(null, logger))
    }

    @Test
    fun `split layout read`() {
        assertEquals(LayoutMode.SPLIT, LayoutMode.fromConfig("SPLIT", logger))
    }
}

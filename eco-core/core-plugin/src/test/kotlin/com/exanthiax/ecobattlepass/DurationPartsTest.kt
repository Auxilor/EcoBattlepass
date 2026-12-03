package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.core.time.DurationParts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DurationPartsTest {
    @Test
    fun `splits a duration`() {
        val millis = (2 * 86_400 + 3 * 3_600 + 4 * 60 + 5) * 1000L

        assertEquals(DurationParts(days = 2, hours = 3, minutes = 4, seconds = 5), DurationParts.fromMillis(millis))
    }

    @Test
    fun `zero is all zero`() {
        assertEquals(DurationParts(days = 0, hours = 0, minutes = 0, seconds = 0), DurationParts.fromMillis(0))
    }

    @Test
    fun `part seconds round down`() {
        assertEquals(DurationParts(days = 0, hours = 0, minutes = 0, seconds = 1), DurationParts.fromMillis(1999))
    }
}

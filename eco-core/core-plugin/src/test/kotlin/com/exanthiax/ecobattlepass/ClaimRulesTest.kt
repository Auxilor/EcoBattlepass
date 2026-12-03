package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.passes.model.ClaimAction
import com.exanthiax.ecobattlepass.passes.model.ClaimRules
import com.exanthiax.ecobattlepass.passes.model.ReceivedTierState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ClaimRulesTest {
    @Test
    fun `unclaimed tier claims both`() {
        assertEquals(ClaimAction.BOTH, ClaimRules.decide(ReceivedTierState.NOT_RECEIVED, null, false))
    }

    @Test
    fun `received tier is claimed`() {
        assertEquals(ClaimAction.ALREADY_CLAIMED, ClaimRules.decide(ReceivedTierState.RECEIVED, null, true))
    }

    @Test
    fun `free claimed, premium player`() {
        assertEquals(ClaimAction.PREMIUM, ClaimRules.decide(ReceivedTierState.RECEIVED_FREE, null, true))
    }

    @Test
    fun `free claimed, free player`() {
        assertEquals(ClaimAction.ALREADY_CLAIMED, ClaimRules.decide(ReceivedTierState.RECEIVED_FREE, null, false))
    }

    @Test
    fun `premium claimed gives free`() {
        assertEquals(ClaimAction.FREE, ClaimRules.decide(ReceivedTierState.RECEIVED_PREMIUM, null, false))
    }

    @Test
    fun `free track already claimed`() {
        assertEquals(ClaimAction.ALREADY_CLAIMED, ClaimRules.decide(ReceivedTierState.RECEIVED_FREE, "free", true))
    }

    @Test
    fun `premium track needs premium`() {
        assertEquals(ClaimAction.NO_PREMIUM, ClaimRules.decide(ReceivedTierState.NOT_RECEIVED, "premium", false))
    }

    @Test
    fun `premium track claims premium`() {
        assertEquals(ClaimAction.PREMIUM, ClaimRules.decide(ReceivedTierState.RECEIVED_FREE, "premium", true))
    }

    @Test
    fun `unknown track is invalid`() {
        assertEquals(ClaimAction.INVALID_TRACK, ClaimRules.decide(ReceivedTierState.NOT_RECEIVED, "gold", true))
    }
}

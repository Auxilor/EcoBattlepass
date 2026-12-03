package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.passes.model.ReceivedTierState
import com.exanthiax.ecobattlepass.passes.model.TierClaims
import com.exanthiax.ecobattlepass.passes.model.TierSaveIds
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TierClaimsTest {
    private val ids = TierSaveIds(3)

    @Test
    fun `nothing claimed`() {
        assertEquals(
            ReceivedTierState.NOT_RECEIVED,
            TierClaims.state(received = emptyList(), ids = ids, hasFreeRewards = true, hasPremiumRewards = true)
        )
    }

    @Test
    fun `full id means received`() {
        assertEquals(
            ReceivedTierState.RECEIVED,
            TierClaims.state(received = listOf("bptier_3"), ids = ids, hasFreeRewards = true, hasPremiumRewards = true)
        )
    }

    @Test
    fun `both sides means received`() {
        val received = listOf("bptier_3_free", "bptier_3_premium")

        assertEquals(
            ReceivedTierState.RECEIVED,
            TierClaims.state(received = received, ids = ids, hasFreeRewards = true, hasPremiumRewards = true)
        )
    }

    @Test
    fun `free side only`() {
        assertEquals(
            ReceivedTierState.RECEIVED_FREE,
            TierClaims.state(
                received = listOf("bptier_3_free"),
                ids = ids,
                hasFreeRewards = true,
                hasPremiumRewards = true
            )
        )
    }

    @Test
    fun `free side, no premium rewards`() {
        assertEquals(
            ReceivedTierState.RECEIVED,
            TierClaims.state(
                received = listOf("bptier_3_free"),
                ids = ids,
                hasFreeRewards = true,
                hasPremiumRewards = false
            )
        )
    }

    @Test
    fun `premium side, no free rewards`() {
        assertEquals(
            ReceivedTierState.RECEIVED,
            TierClaims.state(
                received = listOf("bptier_3_premium"),
                ids = ids,
                hasFreeRewards = false,
                hasPremiumRewards = true
            )
        )
    }

    @Test
    fun `both claimed by premium`() {
        assertEquals(listOf("bptier_3"), TierClaims.afterClaimingBoth(listOf("bptier_3_free"), ids, true))
    }

    @Test
    fun `both claimed without premium`() {
        assertEquals(listOf("bptier_3_free"), TierClaims.afterClaimingBoth(emptyList(), ids, false))
    }

    @Test
    fun `premium after free is full`() {
        assertEquals(listOf("bptier_3"), TierClaims.afterClaimingPremium(listOf("bptier_3_free"), ids))
    }

    @Test
    fun `free after premium is full`() {
        assertEquals(listOf("bptier_3"), TierClaims.afterClaimingFree(listOf("bptier_3_premium"), ids))
    }

    @Test
    fun `free alone is added`() {
        assertEquals(listOf("bptier_1", "bptier_3_free"), TierClaims.afterClaimingFree(listOf("bptier_1"), ids))
    }
}

package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.passes.model.ReceivedTierState
import com.exanthiax.ecobattlepass.passes.service.BattlePass
import com.exanthiax.ecobattlepass.passes.service.BattlePassTier
import com.exanthiax.ecobattlepass.passes.service.PremiumService
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimOutcome
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimRequestService
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimResult
import com.exanthiax.ecobattlepass.passes.service.claim.ClaimService
import com.exanthiax.ecobattlepass.passes.service.progression.PassProgressStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ClaimRequestServiceTest {
    private val store = mockk<PassProgressStore>()
    private val premium = mockk<PremiumService>()
    private val claims = mockk<ClaimService>(relaxed = true)
    private val service = ClaimRequestService(store, premium, claims)
    private val player = mockk<Player>()
    private val first = mockk<BattlePassTier> { every { number } returns 1 }
    private val second = mockk<BattlePassTier> { every { number } returns 2 }
    private val pass = mockk<BattlePass> {
        every { tiers } returns listOf(first, second)
        every { getTier(1) } returns first
        every { getTier(2) } returns second
        every { getTier(9) } returns null
    }

    init {
        every { store.tier(player, pass) } returns 1
        every { premium.hasPremium(player, pass) } returns false
        every { claims.state(player, pass, any()) } returns ReceivedTierState.NOT_RECEIVED
    }

    @Test
    fun `unknown tier not found`() {
        assertEquals(ClaimResult(ClaimOutcome.TIER_NOT_FOUND), service.claim(player, pass, 9, null))
    }

    @Test
    fun `tier above player locked`() {
        assertEquals(ClaimResult(ClaimOutcome.NOT_UNLOCKED), service.claim(player, pass, 2, null))
    }

    @Test
    fun `unclaimed tier claims both`() {
        assertEquals(ClaimResult(ClaimOutcome.CLAIMED, 1), service.claim(player, pass, 1, null))
        verify { claims.claimBoth(player, pass, first) }
    }

    @Test
    fun `claimed tier is refused`() {
        every { claims.state(player, pass, 1) } returns ReceivedTierState.RECEIVED

        assertEquals(ClaimResult(ClaimOutcome.ALREADY_CLAIMED), service.claim(player, pass, 1, null))
    }

    @Test
    fun `claim all needs premium`() {
        assertEquals(ClaimResult(ClaimOutcome.NO_PREMIUM), service.claimAll(player, pass, "premium"))
    }

    @Test
    fun `claim all only unlocked`() {
        assertEquals(ClaimResult(ClaimOutcome.CLAIMED, 1), service.claimAll(player, pass, null))
        verify(exactly = 0) { claims.claimBoth(player, pass, second) }
    }

    @Test
    fun `claim all with none left`() {
        every { claims.state(player, pass, any()) } returns ReceivedTierState.RECEIVED

        assertEquals(ClaimResult(ClaimOutcome.NOTHING_TO_CLAIM), service.claimAll(player, pass, null))
    }

    @Test
    fun `claim all bad track`() {
        assertEquals(ClaimResult(ClaimOutcome.INVALID_TRACK), service.claimAll(player, pass, "gold"))
    }
}

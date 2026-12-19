package wiki.ecohub.ecobattlepass

import wiki.ecohub.ecobattlepass.api.pass.ReceivedTierState
import wiki.ecohub.ecobattlepass.api.pass.TierType
import wiki.ecohub.ecobattlepass.passes.service.BattlePass
import wiki.ecohub.ecobattlepass.passes.service.BattlePassService
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimOutcome
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimRequestService
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimResult
import wiki.ecohub.ecobattlepass.passes.service.claim.ClaimService
import wiki.ecohub.ecobattlepass.passes.service.claim.TierClaimService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TierClaimServiceTest {
    private val passes = mockk<BattlePassService>()
    private val claims = mockk<ClaimService>()
    private val requests = mockk<ClaimRequestService>()
    private val service = TierClaimService(passes, claims, requests)
    private val player = mockk<Player>()
    private val pass = mockk<BattlePass>()

    init {
        every { passes.loaded(pass) } returns pass
    }

    @Test
    fun `track named as in command`() {
        every { requests.claim(player, pass, 2, "premium") } returns ClaimResult(ClaimOutcome.CLAIMED, 1)

        assertTrue(service.claim(player, pass, 2, TierType.PREMIUM))
    }

    @Test
    fun `no track claims both`() {
        every { requests.claim(player, pass, 2, null) } returns ClaimResult(ClaimOutcome.ALREADY_CLAIMED)

        assertFalse(service.claim(player, pass, 2))
    }

    @Test
    fun `claim all counts claimed`() {
        every { requests.claimAll(player, pass, "free") } returns ClaimResult(ClaimOutcome.CLAIMED, 3)

        assertEquals(3, service.claimAll(player, pass, TierType.FREE))
    }

    @Test
    fun `nothing claimed is zero`() {
        every { requests.claimAll(player, pass, null) } returns ClaimResult(ClaimOutcome.NOTHING_TO_CLAIM)

        assertEquals(0, service.claimAll(player, pass))
    }

    @Test
    fun `claim state passed on`() {
        every { claims.state(player, pass, 4) } returns ReceivedTierState.RECEIVED_FREE

        assertEquals(ReceivedTierState.RECEIVED_FREE, service.getClaimState(player, pass, 4))
    }

    @Test
    fun `claimable count passed on`() {
        every { claims.claimable(player, pass) } returns 5

        assertEquals(5, service.getClaimableCount(player, pass))
    }
}

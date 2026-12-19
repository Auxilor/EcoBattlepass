package wiki.ecohub.ecobattlepass

import wiki.ecohub.ecobattlepass.api.claim.TierClaimsManager
import wiki.ecohub.ecobattlepass.api.pass.BattlePassesManager
import wiki.ecohub.ecobattlepass.api.progress.PassProgressManager
import wiki.ecohub.ecobattlepass.api.quest.CategoriesManager
import wiki.ecohub.ecobattlepass.api.quest.QuestProgressManager
import wiki.ecohub.ecobattlepass.api.reward.RewardsManager
import wiki.ecohub.ecobattlepass.core.api.EcoBattlePassServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class EcoBattlePassServicesTest {
    @Test
    fun `api exposes each manager`() {
        val passes = mockk<BattlePassesManager>()
        val progress = mockk<PassProgressManager>()
        val claims = mockk<TierClaimsManager>()
        val categories = mockk<CategoriesManager>()
        val quests = mockk<QuestProgressManager>()
        val rewards = mockk<RewardsManager>()

        val api = EcoBattlePassServices(passes, progress, claims, categories, quests, rewards)

        assertSame(passes, api.passes)
        assertSame(progress, api.progress)
        assertSame(claims, api.claims)
        assertSame(categories, api.categories)
        assertSame(quests, api.quests)
        assertSame(rewards, api.rewards)
    }
}

package com.exanthiax.ecobattlepass

import com.exanthiax.ecobattlepass.api.quest.ActiveQuest as ActiveQuestApi
import com.exanthiax.ecobattlepass.api.quest.ActiveTask as ActiveTaskApi
import com.exanthiax.ecobattlepass.quests.service.QuestProgressService
import com.exanthiax.ecobattlepass.quests.service.category.Category
import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import com.exanthiax.ecobattlepass.quests.service.quest.ActiveQuest
import com.exanthiax.ecobattlepass.quests.service.quest.QuestCompletionService
import com.exanthiax.ecobattlepass.quests.service.task.ActiveTask
import com.exanthiax.ecobattlepass.quests.service.task.TaskProgressService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class QuestProgressServiceTest {
    private val categories = mockk<CategoryService>()
    private val completion = mockk<QuestCompletionService>()
    private val tasks = mockk<TaskProgressService>(relaxed = true)
    private val service = QuestProgressService(categories, completion, tasks)
    private val player = mockk<Player>()
    private val task = mockk<ActiveTask> { every { id } returns "mine" }
    private val quest = mockk<ActiveQuest> {
        every { id } returns "mining"
        every { allTasks } returns listOf(task)
    }
    private val questView = mockk<ActiveQuestApi> {
        every { id } returns "mining"
        every { categoryId } returns "daily"
    }
    private val taskView = mockk<ActiveTaskApi> {
        every { id } returns "mine"
        every { quest } returns questView
    }

    init {
        every { categories.getCategory("daily") } returns mockk<Category> { every { quests } returns listOf(quest) }
    }

    @Test
    fun `quest completion read`() {
        every { completion.isCompleted(player, quest) } returns true

        assertTrue(service.isCompleted(player, questView))
    }

    @Test
    fun `task progress read`() {
        every { tasks.isCompleted(player, task) } returns true
        every { tasks.progress(player, task) } returns 3.0

        assertTrue(service.isCompleted(player, taskView))
        assertEquals(3.0, service.getXp(player, taskView))
    }

    @Test
    fun `xp given to loaded task`() {
        service.giveXp(player, taskView, 5.0)

        verify { tasks.giveXp(player, task, 5.0) }
    }

    @Test
    fun `complete uses loaded task`() {
        service.complete(player, taskView)

        verify { tasks.complete(player, task) }
    }

    @Test
    fun `unknown category rejected`() {
        every { categories.getCategory("daily") } returns null

        assertThrows(IllegalArgumentException::class.java) { service.reset(player, taskView) }
    }
}

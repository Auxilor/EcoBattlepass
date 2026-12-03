package com.exanthiax.ecobattlepass.quests.service.task

import com.exanthiax.ecobattlepass.quests.service.category.CategoryService
import java.util.logging.Logger

/** Binds the counters of every task in an active category, and unbinds the rest. */
class TaskBindingService(
    private val categories: CategoryService,
    private val progress: TaskProgressService,
    private val logger: Logger
) {
    fun bind(task: ActiveTask) {
        task.bind(progress.accumulatorFor(task))
    }

    fun unbindAll() {
        categories.activeTasks().forEach { it.unbind() }
    }

    fun update() {
        unbindAll()

        val active = categories.getCategories().filter { it.isActive }.flatMap { category ->
            category.quests.flatMap { it.tasks }
        }

        active.forEach { bind(it) }

        logger.info("Rebound ${active.size} tasks")
    }

    /** Updates the bindings when a category has opened or closed since the last update. */
    fun tick() {
        val categories = categories.getCategories()

        if (categories.any { it.isActive != it.consideredActive }) {
            update()
            categories.forEach { it.consideredActive = it.isActive }
        }
    }
}

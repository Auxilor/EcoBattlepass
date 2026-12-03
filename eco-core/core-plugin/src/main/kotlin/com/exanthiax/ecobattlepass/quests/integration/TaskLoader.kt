package com.exanthiax.ecobattlepass.quests.integration

import com.exanthiax.ecobattlepass.core.error.LoadContext
import com.exanthiax.ecobattlepass.core.registry.ConfigLoader
import com.exanthiax.ecobattlepass.quests.service.task.BattleTask
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.counter.Counters

class TaskLoader : ConfigLoader<BattleTask> {
    override fun load(id: String, config: Config, context: LoadContext): BattleTask = BattleTask(
        id = id,
        counters = config.getSubsections("xp-gain-methods").mapNotNull {
            Counters.compile(it, context.violationContext)
        },
        name = config.displayName(),
        lore = config.getStrings("display.lore"),
        item = Items.lookup(config.getString("display.item"))
    )
}

/** `display.name`, or the older `display.display-name`. */
internal fun Config.displayName(): String =
    if (has("display.name")) getString("display.name") else getString("display.display-name")

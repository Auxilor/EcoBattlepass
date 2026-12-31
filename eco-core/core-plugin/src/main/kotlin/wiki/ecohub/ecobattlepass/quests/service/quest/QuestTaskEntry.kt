package wiki.ecohub.ecobattlepass.quests.service.quest

import wiki.ecohub.ecobattlepass.quests.service.task.BattleTask

/** A task a quest can pick, and the task XP it needs in that quest. */
class QuestTaskEntry(val task: BattleTask, val requiredXp: Double)

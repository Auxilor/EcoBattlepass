package com.exanthiax.ecobattlepass.passes.service

import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve

/** The XP curve of a battle pass and its tiers, one for every level from 1 to the curve's max. */
class PassLevels(
    val curve: LevelCurve,
    /** Warns about an unusable curve requirement once per pass per level, not once per grant. */
    val brokenLevelWarnings: BrokenLevelWarnings,
    val tiers: List<BattlePassTier>
)

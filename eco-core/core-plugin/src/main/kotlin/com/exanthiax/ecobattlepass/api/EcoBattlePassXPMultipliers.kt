package com.exanthiax.ecobattlepass.api

import com.exanthiax.ecobattlepass.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.XpMultipliers

/** This player's battle pass XP multiplier from permissions. */
val Player.bpExperienceMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)

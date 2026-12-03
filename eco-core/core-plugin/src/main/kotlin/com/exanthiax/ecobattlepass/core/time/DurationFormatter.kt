package com.exanthiax.ecobattlepass.core.time

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString

/** Writes a duration in the `time-format` set in config.yml. */
class DurationFormatter(private val plugin: EcoPlugin) {
    fun format(millis: Long): String {
        val parts = DurationParts.fromMillis(millis)
        val config = plugin.configYml

        val lines = listOfNotNull(
            parts.days.takeIf { it > 0 }?.let { config.getFormattedString("time-format.days").withValue(it) },
            parts.hours.takeIf { it > 0 }?.let { config.getFormattedString("time-format.hours").withValue(it) },
            parts.minutes.takeIf { it > 0 }?.let { config.getFormattedString("time-format.minutes").withValue(it) },
            config.getFormattedString("time-format.seconds").withValue(parts.seconds)
        )

        return lines.joinToString(config.getFormattedString("time-format.split"))
    }

    private fun String.withValue(value: Int): String = replace(oldValue = "%value%", newValue = value.toNiceString())
}

package com.exanthiax.ecobattlepass.core.time

/** A duration split into whole days, hours, minutes and seconds. */
data class DurationParts(val days: Int, val hours: Int, val minutes: Int, val seconds: Int) {
    companion object {
        private const val SECONDS_PER_MILLI = 0.001
        private const val SECONDS_IN_MINUTE = 60
        private const val SECONDS_IN_HOUR = 3600
        private const val SECONDS_IN_DAY = 86_400

        fun fromMillis(millis: Long): DurationParts {
            val totalSeconds = millis * SECONDS_PER_MILLI

            return DurationParts(
                days = (totalSeconds / SECONDS_IN_DAY).toInt(),
                hours = (totalSeconds % SECONDS_IN_DAY / SECONDS_IN_HOUR).toInt(),
                minutes = (totalSeconds % SECONDS_IN_HOUR / SECONDS_IN_MINUTE).toInt(),
                seconds = (totalSeconds % SECONDS_IN_MINUTE).toInt()
            )
        }
    }
}

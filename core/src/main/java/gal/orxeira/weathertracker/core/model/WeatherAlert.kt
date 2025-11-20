package gal.orxeira.weathertracker.core.model

import java.time.ZonedDateTime

/**
 * Represents a government-issued weather alert.
 */
data class WeatherAlert(
    val event: String,
    val sender: String,
    val description: String,
    val startTime: ZonedDateTime,
    val endTime: ZonedDateTime
)
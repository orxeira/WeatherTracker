package gal.orxeira.weathertracker.core.model

import java.time.LocalDate

/**
 * Represents the weather forecast for a single day.
 * This is the clean, domain-specific model for use in the UI.
 */
data class DailyForecast(
    val date: LocalDate,
    val maxTemperature: Int,
    val minTemperature: Int,
    val description: String,
    val summary: String,
    val humidity: Int,
    val windSpeed: Double,
    val probabilityOfPrecipitation: Double,
    val feelsLike: Int,
    val icon: String,
    val alerts: List<WeatherAlert>
)
package gal.orxeira.weathertracker.data.database.entities

import androidx.room.Embedded
import androidx.room.Relation

/**
 * A data class that models the one-to-many relationship between
 * [DailyForecastEntity] (parent) and [WeatherAlertEntity] (children).
 */
data class DailyForecastWithAlerts(
    @Embedded
    val forecast: DailyForecastEntity,

    @Relation(
        parentColumn = "date",
        entityColumn = "forecastDate"
    )
    val alerts: List<WeatherAlertEntity>
)
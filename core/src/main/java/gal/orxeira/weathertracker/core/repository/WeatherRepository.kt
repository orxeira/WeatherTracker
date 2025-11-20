package gal.orxeira.weathertracker.core.repository

import gal.orxeira.weathertracker.core.model.DailyForecast
import kotlinx.coroutines.flow.Flow

/**
 * Interface for accessing weather data.
 */
interface WeatherRepository {
    /**
     * Retrieves the 7-day weather forecast.
     *
     * @return A Flow that emits a list of [DailyForecast]s.
     */
    fun get7DayForecast(): Flow<List<DailyForecast>>

    /**
     * Retrieves the forecast for a single day.
     *
     * @param date The date of the forecast to retrieve.
     * @return A Flow that emits the [DailyForecast] for the given date.
     */
    fun getForecastForDay(date: String): Flow<DailyForecast>
}
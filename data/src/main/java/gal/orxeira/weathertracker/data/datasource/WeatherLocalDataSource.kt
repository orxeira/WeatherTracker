package gal.orxeira.weathertracker.data.datasource

import gal.orxeira.weathertracker.data.database.entities.DailyForecastEntity
import gal.orxeira.weathertracker.data.database.entities.DailyForecastWithAlerts
import gal.orxeira.weathertracker.data.database.entities.WeatherAlertEntity
import kotlinx.coroutines.flow.Flow

interface WeatherLocalDataSource {
    fun get7DayForecast(): Flow<List<DailyForecastWithAlerts>>
    fun getForecastForDay(date: Long): Flow<DailyForecastWithAlerts?>
    suspend fun insertForecasts(forecasts: List<DailyForecastEntity>)
    suspend fun insertAlerts(alerts: List<WeatherAlertEntity>)
    suspend fun clearAll()
}
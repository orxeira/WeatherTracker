package gal.orxeira.weathertracker.data.datasource

import gal.orxeira.weathertracker.data.database.entities.DailyForecastEntity
import gal.orxeira.weathertracker.data.database.entities.DailyForecastWithAlerts
import gal.orxeira.weathertracker.data.database.ForecastDao
import gal.orxeira.weathertracker.data.database.entities.WeatherAlertEntity
import kotlinx.coroutines.flow.Flow

class WeatherLocalDataSourceImpl(
    private val forecastDao: ForecastDao
) : WeatherLocalDataSource {

    override fun get7DayForecast(): Flow<List<DailyForecastWithAlerts>> {
        return forecastDao.get7DayForecast()
    }

    override fun getForecastForDay(date: Long): Flow<DailyForecastWithAlerts?> {
        return forecastDao.getForecastForDay(date)
    }

    override suspend fun insertForecasts(forecasts: List<DailyForecastEntity>) {
        forecastDao.insertForecasts(forecasts)
    }

    override suspend fun insertAlerts(alerts: List<WeatherAlertEntity>) {
        forecastDao.insertAlerts(alerts)
    }

    override suspend fun clearAll() {
        forecastDao.clearAll()
    }
}
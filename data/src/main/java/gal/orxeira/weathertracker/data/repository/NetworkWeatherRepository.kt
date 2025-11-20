package gal.orxeira.weathertracker.data.repository

import android.util.Log
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.model.WeatherAlert
import gal.orxeira.weathertracker.core.provider.LocationProvider
import gal.orxeira.weathertracker.core.repository.WeatherRepository
import gal.orxeira.weathertracker.data.database.entities.DailyForecastEntity
import gal.orxeira.weathertracker.data.database.entities.DailyForecastWithAlerts
import gal.orxeira.weathertracker.data.database.entities.WeatherAlertEntity
import gal.orxeira.weathertracker.data.datasource.WeatherLocalDataSource
import gal.orxeira.weathertracker.data.datasource.WeatherRemoteDataSource
import gal.orxeira.weathertracker.data.network.dto.AlertDto
import gal.orxeira.weathertracker.data.network.dto.DailyForecastDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.roundToInt

class NetworkWeatherRepository(
    private val remoteDataSource: WeatherRemoteDataSource,
    private val localDataSource: WeatherLocalDataSource,
    private val locationProvider: LocationProvider
) : WeatherRepository {

    override fun get7DayForecast(): Flow<List<DailyForecast>> = channelFlow {
        val cachedData = localDataSource.get7DayForecast().first()

        if (cachedData.isNotEmpty()) {
            launch {
                try {
                    refreshForecasts()
                } catch (e: Exception) {
                    Log.e("NetworkWeatherRepository", "Background refresh failed", e)
                }
            }
            
            localDataSource.get7DayForecast().collect { entities ->
                send(entities.map { it.toDomainModel() })
            }
        } else {
            try {
                refreshForecasts()
            } catch (e: Exception) {
                throw e
            }

            localDataSource.get7DayForecast().collect { entities ->
                send(entities.map { it.toDomainModel() })
            }
        }
    }

    private suspend fun refreshForecasts() {
        val location = locationProvider.getCurrentLocation().first()
        val networkResponse = remoteDataSource.getWeather(location.latitude, location.longitude)
        val apiAlerts = networkResponse.alerts ?: emptyList()

        val forecastEntities = mutableListOf<DailyForecastEntity>()
        val alertEntities = mutableListOf<WeatherAlertEntity>()

        networkResponse.daily.take(7).forEach { dailyDto ->
            val forecastDate = Instant.ofEpochSecond(dailyDto.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
            
            forecastEntities.add(dailyDto.toEntity())

            val relevantAlerts = apiAlerts.filter {
                val alertStartDate = Instant.ofEpochSecond(it.start).atZone(ZoneId.systemDefault()).toLocalDate()
                val alertEndDate = Instant.ofEpochSecond(it.end).atZone(ZoneId.systemDefault()).toLocalDate()
                !forecastDate.isBefore(alertStartDate) && !forecastDate.isAfter(alertEndDate)
            }

            alertEntities.addAll(relevantAlerts.map { it.toEntity(forecastDate) })
        }

        localDataSource.clearAll()
        localDataSource.insertForecasts(forecastEntities)
        localDataSource.insertAlerts(alertEntities)
    }

    override fun getForecastForDay(date: String): Flow<DailyForecast> {
        val dateAsLong = LocalDate.parse(date).toEpochDay()
        return localDataSource.getForecastForDay(dateAsLong)
            .map { entity ->
                entity?.toDomainModel() ?: throw Exception("Forecast for $date not found after refresh.")
            }
    }
}

private fun DailyForecastWithAlerts.toDomainModel(): DailyForecast {
    return DailyForecast(
        date = this.forecast.date,
        maxTemperature = this.forecast.maxTemperature,
        minTemperature = this.forecast.minTemperature,
        description = this.forecast.description,
        summary = this.forecast.summary,
        humidity = this.forecast.humidity,
        windSpeed = this.forecast.windSpeed,
        probabilityOfPrecipitation = this.forecast.probabilityOfPrecipitation,
        feelsLike = this.forecast.feelsLike,
        icon = this.forecast.icon,
        alerts = this.alerts.map { it.toDomainModel() }
    )
}

private fun WeatherAlertEntity.toDomainModel(): WeatherAlert {
    return WeatherAlert(
        event = this.event,
        sender = this.senderName,
        description = this.description,
        startTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(this.start), ZoneId.systemDefault()),
        endTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(this.end), ZoneId.systemDefault())
    )
}

private fun DailyForecastDto.toEntity(): DailyForecastEntity {
    return DailyForecastEntity(
        date = Instant.ofEpochSecond(this.timestamp).atZone(ZoneId.systemDefault()).toLocalDate(),
        maxTemperature = this.temp.max.roundToInt(),
        minTemperature = this.temp.min.roundToInt(),
        description = this.weather.firstOrNull()?.description ?: "No description",
        summary = this.summary,
        humidity = this.humidity,
        windSpeed = this.windSpeed,
        probabilityOfPrecipitation = this.probabilityOfPrecipitation,
        feelsLike = this.feelsLike.day.roundToInt(),
        icon = this.weather.firstOrNull()?.icon ?: ""
    )
}

private fun AlertDto.toEntity(forecastDate: LocalDate): WeatherAlertEntity {
    return WeatherAlertEntity(
        forecastDate = forecastDate,
        senderName = this.senderName,
        event = this.event,
        start = this.start,
        end = this.end,
        description = this.description
    )
}
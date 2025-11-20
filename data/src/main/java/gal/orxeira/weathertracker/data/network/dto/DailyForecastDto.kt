package gal.orxeira.weathertracker.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DailyForecastDto(
    @SerialName("dt")
    val timestamp: Long,

    @SerialName("summary")
    val summary: String,

    @SerialName("temp")
    val temp: TemperatureDto,

    @SerialName("feels_like")
    val feelsLike: FeelsLikeDto,

    @SerialName("pressure")
    val pressure: Int,

    @SerialName("humidity")
    val humidity: Int,

    @SerialName("wind_speed")
    val windSpeed: Double,

    @SerialName("weather")
    val weather: List<WeatherDto>,

    @SerialName("pop")
    val probabilityOfPrecipitation: Double // Probability of precipitation
)

@Serializable
data class TemperatureDto(
    @SerialName("min")
    val min: Double,

    @SerialName("max")
    val max: Double
)

@Serializable
data class FeelsLikeDto(
    @SerialName("day")
    val day: Double
)

@Serializable
data class WeatherDto(
    @SerialName("description")
    val description: String,

    @SerialName("icon")
    val icon: String
)
package gal.orxeira.weathertracker.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OneCallResponse(
    @SerialName("daily")
    val daily: List<DailyForecastDto>,

    @SerialName("alerts")
    val alerts: List<AlertDto>? = null
)
package gal.orxeira.weathertracker.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AlertDto(
    @SerialName("sender_name")
    val senderName: String,

    @SerialName("event")
    val event: String,

    @SerialName("start")
    val start: Long, // Unix timestamp

    @SerialName("end")
    val end: Long, // Unix timestamp

    @SerialName("description")
    val description: String
)
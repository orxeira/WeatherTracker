package gal.orxeira.weathertracker.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "weather_alerts",
    foreignKeys = [
        ForeignKey(
            entity = DailyForecastEntity::class,
            parentColumns = ["date"],
            childColumns = ["forecastDate"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WeatherAlertEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val forecastDate: LocalDate, // Foreign key to link to the daily forecast
    val senderName: String,
    val event: String,
    val start: Long,
    val end: Long,
    val description: String
)
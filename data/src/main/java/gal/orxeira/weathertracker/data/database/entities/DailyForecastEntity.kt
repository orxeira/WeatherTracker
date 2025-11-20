package gal.orxeira.weathertracker.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import java.time.LocalDate

@Entity(tableName = "daily_forecast")
data class DailyForecastEntity(
    @PrimaryKey
    val date: LocalDate,
    val maxTemperature: Int,
    val minTemperature: Int,
    val description: String,
    val summary: String,
    val humidity: Int,
    val windSpeed: Double,
    val probabilityOfPrecipitation: Double,
    val feelsLike: Int,
    val icon: String
)

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDate? {
        return value?.let { LocalDate.ofEpochDay(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }
}
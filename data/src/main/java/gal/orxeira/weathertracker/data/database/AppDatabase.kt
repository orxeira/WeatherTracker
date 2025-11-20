package gal.orxeira.weathertracker.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import gal.orxeira.weathertracker.data.database.entities.Converters
import gal.orxeira.weathertracker.data.database.entities.DailyForecastEntity
import gal.orxeira.weathertracker.data.database.entities.WeatherAlertEntity

@Database(
    entities = [DailyForecastEntity::class, WeatherAlertEntity::class],
    version = 6, // Incremented version
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun forecastDao(): ForecastDao
}
package gal.orxeira.weathertracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import gal.orxeira.weathertracker.data.database.entities.DailyForecastEntity
import gal.orxeira.weathertracker.data.database.entities.DailyForecastWithAlerts
import gal.orxeira.weathertracker.data.database.entities.WeatherAlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ForecastDao {

    @Transaction
    @Query("SELECT * FROM daily_forecast ORDER BY date ASC LIMIT 7")
    fun get7DayForecast(): Flow<List<DailyForecastWithAlerts>>

    @Transaction
    @Query("SELECT * FROM daily_forecast WHERE date = :date")
    fun getForecastForDay(date: Long): Flow<DailyForecastWithAlerts?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForecasts(forecasts: List<DailyForecastEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<WeatherAlertEntity>)

    @Query("DELETE FROM daily_forecast")
    suspend fun clearForecasts()

    @Query("DELETE FROM weather_alerts")
    suspend fun clearAlerts()
    
    @Transaction
    suspend fun clearAll() {
        clearAlerts()
        clearForecasts()
    }
}
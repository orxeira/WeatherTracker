package gal.orxeira.weathertracker.data.datasource
import gal.orxeira.weathertracker.data.database.ForecastDao
import gal.orxeira.weathertracker.data.database.entities.DailyForecastEntity
import gal.orxeira.weathertracker.data.database.entities.DailyForecastWithAlerts
import gal.orxeira.weathertracker.data.database.entities.WeatherAlertEntity
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class WeatherLocalDataSourceTest {

    private val dao: ForecastDao = mockk(relaxed = true)
    private val dataSource = WeatherLocalDataSourceImpl(dao)

    @Test
    fun `get7DayForecast calls dao`() {
        // Given
        val expectedFlow = flowOf(listOf<DailyForecastWithAlerts>())
        every { dao.get7DayForecast() } returns expectedFlow

        // When
        dataSource.get7DayForecast()

        // Then
        verify { dao.get7DayForecast() }
    }

    @Test
    fun `getForecastForDay calls dao`() {
        // Given
        val date = 12345L
        val expectedFlow = flowOf<DailyForecastWithAlerts?>(null)
        every { dao.getForecastForDay(date) } returns expectedFlow

        // When
        dataSource.getForecastForDay(date)

        // Then
        verify { dao.getForecastForDay(date) }
    }

    @Test
    fun `insertForecasts calls dao`() = runTest {
        // Given
        val forecasts = listOf<DailyForecastEntity>(mockk())

        // When
        dataSource.insertForecasts(forecasts)

        // Then
        coVerify { dao.insertForecasts(forecasts) }
    }

    @Test
    fun `insertAlerts calls dao`() = runTest {
        // Given
        val alerts = listOf<WeatherAlertEntity>(mockk())

        // When
        dataSource.insertAlerts(alerts)

        // Then
        coVerify { dao.insertAlerts(alerts) }
    }

    @Test
    fun `clearAll calls dao`() = runTest {
        // When
        dataSource.clearAll()

        // Then
        coVerify { dao.clearAll() }
    }
}
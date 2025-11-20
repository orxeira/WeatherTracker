package gal.orxeira.weathertracker.data.repository

import app.cash.turbine.test
import gal.orxeira.weathertracker.core.model.Location
import gal.orxeira.weathertracker.core.provider.LocationProvider
import gal.orxeira.weathertracker.data.database.entities.DailyForecastWithAlerts
import gal.orxeira.weathertracker.data.datasource.WeatherLocalDataSource
import gal.orxeira.weathertracker.data.datasource.WeatherRemoteDataSource
import gal.orxeira.weathertracker.data.network.dto.OneCallResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class NetworkWeatherRepositoryTest {

    private val remoteDataSource: WeatherRemoteDataSource = mockk()
    private val localDataSource: WeatherLocalDataSource = mockk(relaxed = true)
    private val locationProvider: LocationProvider = mockk()

    private val repository = NetworkWeatherRepository(
        remoteDataSource = remoteDataSource,
        localDataSource = localDataSource,
        locationProvider = locationProvider
    )

    @Test
    fun `when cache is empty, it should fetch from network and update cache`() = runTest {
        // Given
        val networkResponse = createFakeNetworkResponse()
        every { localDataSource.get7DayForecast() } returns flowOf(
            emptyList(),
            listOf(createFakeDailyForecastWithAlerts())
        )
        every { locationProvider.getCurrentLocation() } returns flowOf(Location(0.0, 0.0))
        coEvery { remoteDataSource.getWeather(any(), any()) } returns networkResponse

        // When
        repository.get7DayForecast().test {
            // Then
            // 1. It should emit the cached data (which is empty at first)
            assertEquals(emptyList<DailyForecastWithAlerts>(), awaitItem())

            // 2. It should then emit the new data after the network fetch
            val secondEmission = awaitItem()
            assertEquals(1, secondEmission.size)
            assertEquals("Clear", secondEmission.first().description) // Corrected assertion

            // 3. Verify that the cache was updated
            coVerify { localDataSource.clearAll() }
            coVerify { localDataSource.insertForecasts(any()) }
            coVerify { localDataSource.insertAlerts(any()) }

            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `when cache is full, it should return cache first then refresh`() = runTest {
        // Given
        val initialCache = listOf(createFakeDailyForecastWithAlerts(description = "Cached Data"))
        val networkResponse = createFakeNetworkResponse(description = "Fresh Network Data")
        val updatedCache =
            listOf(createFakeDailyForecastWithAlerts(description = "Fresh Network Data"))
        every { localDataSource.get7DayForecast() } returns flowOf(initialCache, updatedCache)
        every { locationProvider.getCurrentLocation() } returns flowOf(Location(0.0, 0.0))
        coEvery { remoteDataSource.getWeather(any(), any()) } returns networkResponse

        // When
        repository.get7DayForecast().test {
            // Then
            // 1. It should immediately emit the cached data
            val firstEmission = awaitItem()
            assertEquals(1, firstEmission.size)
            assertEquals("Cached Data", firstEmission.first().description)

            // 2. It should then emit the updated data after the background refresh
            val secondEmission = awaitItem()
            assertEquals("Fresh Network Data", secondEmission.first().description)

            // 3. Verify that the refresh logic was called
            coVerify { localDataSource.clearAll() }
            coVerify { localDataSource.insertForecasts(any()) }

            cancelAndConsumeRemainingEvents()
        }
    }
}

// Helper functions to create test data
private fun createFakeNetworkResponse(description: String = "Clear") = OneCallResponse(
    daily = listOf(mockk(relaxed = true) {
        every { weather } returns listOf(mockk(relaxed = true) {
            every { this@mockk.description } returns description
            every { this@mockk.icon } returns "01d"
        })
    }),
    alerts = emptyList()
)

private fun createFakeDailyForecastWithAlerts(description: String = "Clear") =
    DailyForecastWithAlerts(
        forecast = mockk(relaxed = true) {
            every { this@mockk.description } returns description
            every { this@mockk.icon } returns "01d"
        },
        alerts = emptyList()
    )
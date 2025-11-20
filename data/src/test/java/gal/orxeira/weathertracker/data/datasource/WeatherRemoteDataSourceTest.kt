package gal.orxeira.weathertracker.data.datasource

import gal.orxeira.weathertracker.data.network.ApiService
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class WeatherRemoteDataSourceTest {

    private val apiService: ApiService = mockk(relaxed = true)
    private val dataSource = WeatherRemoteDataSourceImpl(apiService)

    @Test
    fun `getWeather calls apiService with correct parameters`() = runTest {
        // Given
        val lat = 40.0
        val lon = -3.0

        // When
        dataSource.getWeather(lat, lon)

        // Then
        coVerify { apiService.getWeather(lat, lon) }
    }
}
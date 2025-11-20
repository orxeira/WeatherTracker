package gal.orxeira.weathertracker.feature_weather.ui.forecast

import app.cash.turbine.test
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.repository.WeatherRepository
import gal.orxeira.weathertracker.core.ui.ViewState
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class ForecastViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: WeatherRepository = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when repository succeeds, state flows from Loading to Success`() = runTest {
        // Given
        val fakeForecasts = listOf(mockk<DailyForecast>(), mockk<DailyForecast>())
        every { repository.get7DayForecast() } returns flowOf(fakeForecasts)

        // When
        val viewModel = ForecastViewModel(repository)

        // Then
        viewModel.forecastState.test {
            val loadingState = awaitItem()
            assertEquals(true, loadingState is ViewState.Loading)

            val successState = awaitItem()
            assertEquals(true, successState is ViewState.Success)
            assertEquals(fakeForecasts, (successState as ViewState.Success).data)

            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `when repository fails, state flows from Loading to Error`() = runTest {
        // Given
        val errorMessage = "Network Error"
        every { repository.get7DayForecast() } returns flow { throw Exception(errorMessage) }

        // When
        val viewModel = ForecastViewModel(repository)

        // Then
        viewModel.forecastState.test {
            val loadingState = awaitItem()
            assertEquals(true, loadingState is ViewState.Loading)

            val errorState = awaitItem()
            assertEquals(true, errorState is ViewState.Error)
            assertEquals(errorMessage, (errorState as ViewState.Error).message)

            cancelAndConsumeRemainingEvents()
        }
    }
}
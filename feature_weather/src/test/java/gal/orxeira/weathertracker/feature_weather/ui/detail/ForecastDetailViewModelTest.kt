package gal.orxeira.weathertracker.feature_weather.ui.detail

import androidx.lifecycle.SavedStateHandle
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
import java.time.LocalDate

@ExperimentalCoroutinesApi
class ForecastDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository: WeatherRepository = mockk()
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        // Create a SavedStateHandle with the required "date" parameter
        savedStateHandle = SavedStateHandle(mapOf("date" to LocalDate.now().toString()))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when repository succeeds, state flows from Loading to Success`() = runTest {
        // Given
        val fakeForecast = mockk<DailyForecast>()
        every { repository.getForecastForDay(any()) } returns flowOf(fakeForecast)

        // When
        val viewModel = ForecastDetailViewModel(repository, savedStateHandle)

        // Then
        viewModel.detailState.test {
            val loadingState = awaitItem()
            assertEquals(true, loadingState is ViewState.Loading)

            val successState = awaitItem()
            assertEquals(true, successState is ViewState.Success)
            assertEquals(fakeForecast, (successState as ViewState.Success).data)

            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `when repository fails, state flows from Loading to Error`() = runTest {
        // Given
        val errorMessage = "Forecast not found"
        every { repository.getForecastForDay(any()) } returns flow { throw Exception(errorMessage) }

        // When
        val viewModel = ForecastDetailViewModel(repository, savedStateHandle)

        // Then
        viewModel.detailState.test {
            val loadingState = awaitItem()
            assertEquals(true, loadingState is ViewState.Loading)

            val errorState = awaitItem()
            assertEquals(true, errorState is ViewState.Error)
            assertEquals(errorMessage, (errorState as ViewState.Error).message)

            cancelAndConsumeRemainingEvents()
        }
    }
}
package gal.orxeira.weathertracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.repository.WeatherRepository
import gal.orxeira.weathertracker.feature_weather.di.featureWeatherModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest
import java.time.LocalDate

class NavigationTest : KoinTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeForecast = DailyForecast(
        date = LocalDate.now(),
        maxTemperature = 25,
        minTemperature = 15,
        description = "Sunny",
        summary = "A beautiful sunny day",
        humidity = 50,
        windSpeed = 5.0,
        probabilityOfPrecipitation = 0.1,
        feelsLike = 26,
        icon = "01d",
        alerts = emptyList()
    )

    private val fakeRepository = object : WeatherRepository {
        override fun get7DayForecast(): Flow<List<DailyForecast>> {
            return flowOf(listOf(fakeForecast))
        }
        override fun getForecastForDay(date: String): Flow<DailyForecast> {
            return flowOf(fakeForecast)
        }
    }

    @Before
    fun setUp() {
        stopKoin() // Stop any existing Koin instance
        startKoin {
            modules(
                featureWeatherModule,
                module { // Create a fake data module
                    single<WeatherRepository> { fakeRepository }
                }
            )
        }
    }

    @Test
    fun whenForecastItemIsClicked_detailScreenIsDisplayed() {
        // Set the content to your app
        composeTestRule.setContent {
            WeatherTrackerApp()
        }

        // Wait for the list item with the description "Sunny" to appear and click it
        composeTestRule.onNodeWithText("Sunny").performClick()

        // Verify that the detail screen is now displayed by checking for its title
        composeTestRule.onNodeWithText("Forecast Details").assertIsDisplayed()

        // You can also verify specific details are shown
        composeTestRule.onNodeWithText("A beautiful sunny day").assertIsDisplayed()
    }
}
package gal.orxeira.weathertracker.feature_weather.ui.forecast

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.ui.Dimensions
import gal.orxeira.weathertracker.core.ui.ViewState
import gal.orxeira.weathertracker.feature_weather.R
import gal.orxeira.weathertracker.feature_weather.ui.components.ForecastListItem
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate

@Composable
fun ForecastRoute(
    modifier: Modifier = Modifier,
    viewModel: ForecastViewModel = koinViewModel(),
    @StringRes appName: Int,
    onForecastClick: (String) -> Unit
) {
    val state by viewModel.forecastState.collectAsState()

    ForecastScreen(
        modifier = modifier,
        state = state,
        topBarTitle = stringResource(appName),
        onForecastClick = onForecastClick,
        onRetryClick = { viewModel.loadForecast() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    modifier: Modifier = Modifier,
    state: ViewState<List<DailyForecast>>,
    topBarTitle: String,
    onForecastClick: (String) -> Unit,
    onRetryClick: () -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(topBarTitle) })
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state) {
                is ViewState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is ViewState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.message, textAlign = TextAlign.Center)
                        Button(onClick = onRetryClick) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }

                is ViewState.Success -> {
                    ForecastList(
                        forecasts = state.data,
                        onForecastClick = onForecastClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun ForecastList(
    forecasts: List<DailyForecast>,
    onForecastClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimensions.PaddingRegular),
        contentPadding = PaddingValues(Dimensions.PaddingLarge)
    ) {
        items(forecasts) { forecast ->
            ForecastListItem(
                forecast = forecast,
                onClick = { onForecastClick(forecast.date.toString()) })
        }
    }
}

@Preview(showBackground = true, name = "Success State")
@Composable
private fun ForecastScreenSuccessPreview() {
    MaterialTheme {
        ForecastScreen(
            state = ViewState.Success(
                listOf(
                    DailyForecast(
                        date = LocalDate.now(),
                        maxTemperature = 25,
                        minTemperature = 15,
                        description = "Sunny",
                        summary = "Clear skies all day",
                        humidity = 40,
                        windSpeed = 5.5,
                        probabilityOfPrecipitation = 0.0,
                        feelsLike = 24,
                        icon = "01d",
                        alerts = emptyList()
                    ),
                    DailyForecast(
                        date = LocalDate.now().plusDays(1),
                        maxTemperature = 22,
                        minTemperature = 14,
                        description = "Partly Cloudy",
                        summary = "Clouds breaking up in the afternoon",
                        humidity = 55,
                        windSpeed = 8.2,
                        probabilityOfPrecipitation = 0.2,
                        feelsLike = 21,
                        icon = "02d",
                        alerts = emptyList()
                    ),
                    DailyForecast(
                        date = LocalDate.now().plusDays(2),
                        maxTemperature = 18,
                        minTemperature = 12,
                        description = "Rainy",
                        summary = "Constant rain, expect showers",
                        humidity = 85,
                        windSpeed = 12.0,
                        probabilityOfPrecipitation = 0.9,
                        feelsLike = 17,
                        icon = "10d",
                        alerts = emptyList()
                    )
                )
            ),
            topBarTitle = "Preview",
            onForecastClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading State")
@Composable
private fun ForecastScreenLoadingPreview() {
    MaterialTheme {
        ForecastScreen(
            state = ViewState.Loading,
            topBarTitle = "Preview",
            onForecastClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Error State")
@Composable
private fun ForecastScreenErrorPreview() {
    MaterialTheme {
        ForecastScreen(
            state = ViewState.Error("Could not connect to the server. Please check your connection."),
            topBarTitle = "Preview",
            onForecastClick = {},
            onRetryClick = {}
        )
    }
}

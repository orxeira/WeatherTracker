package gal.orxeira.weathertracker.feature_weather.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.model.WeatherAlert
import gal.orxeira.weathertracker.core.ui.Dimensions
import gal.orxeira.weathertracker.core.ui.ViewState
import gal.orxeira.weathertracker.feature_weather.R
import gal.orxeira.weathertracker.feature_weather.ui.components.AlertsCard
import gal.orxeira.weathertracker.feature_weather.ui.components.DetailCard
import gal.orxeira.weathertracker.feature_weather.ui.components.InfoCard
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter


@Composable
fun ForecastDetailRoute(
    modifier: Modifier = Modifier,
    viewModel: ForecastDetailViewModel = koinViewModel(),
    onUpClick: () -> Unit
) {
    val state by viewModel.detailState.collectAsState()

    ForecastDetailScreen(
        modifier = modifier,
        state = state,
        onUpClick = onUpClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastDetailScreen(
    onUpClick: () -> Unit,
    state: ViewState<DailyForecast>,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.forecast_details)) },
                navigationIcon = {
                    IconButton(onClick = onUpClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                is ViewState.Loading -> {
                    CircularProgressIndicator()
                }

                is ViewState.Error -> {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }

                is ViewState.Success -> {
                    val forecast = state.data
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Dimensions.PaddingLarge),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = Dimensions.PaddingExtraLarge),
                        verticalArrangement = Arrangement.spacedBy(Dimensions.PaddingLarge)
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = Dimensions.PaddingLarge),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = forecast.date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(Dimensions.PaddingLarge))

                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(Dimensions.IconSizeGiant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AsyncImage(
                                            model = stringResource(
                                                R.string.icon_url_large,
                                                forecast.icon
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier.size(Dimensions.IconSizeExtraLarge)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(Dimensions.PaddingLarge))

                                Row(
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.temp_unit,
                                            forecast.maxTemperature
                                        ),
                                        style = MaterialTheme.typography.displayLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.size(Dimensions.PaddingMedium))
                                    Text(
                                        text = "/ " + stringResource(
                                            R.string.temp_unit,
                                            forecast.minTemperature
                                        ),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = Dimensions.PaddingMedium)
                                    )
                                }

                                Text(
                                    text = forecast.description.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        if (forecast.alerts.isNotEmpty()) {
                            item {
                                AlertsCard(alerts = forecast.alerts)
                            }
                        }

                        item {
                            InfoCard(title = R.string.summary, icon = Icons.Default.Info) {
                                Text(
                                    text = forecast.summary,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimensions.PaddingLarge)
                            ) {
                                DetailCard(
                                    modifier = Modifier.weight(1f),
                                    title = R.string.feels_like,
                                    value = stringResource(R.string.temp_unit, forecast.feelsLike),
                                    icon = Icons.Default.Thermostat
                                )
                                DetailCard(
                                    modifier = Modifier.weight(1f),
                                    title = R.string.humidity,
                                    value = stringResource(
                                        R.string.percent_unit,
                                        forecast.humidity
                                    ),
                                    icon = Icons.Default.WaterDrop
                                )
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimensions.PaddingLarge)
                            ) {
                                DetailCard(
                                    modifier = Modifier.weight(1f),
                                    title = R.string.wind,
                                    value = stringResource(
                                        R.string.wind_speed_unit,
                                        forecast.windSpeed
                                    ),
                                    icon = Icons.Default.Air
                                )
                                DetailCard(
                                    modifier = Modifier.weight(1f),
                                    title = R.string.precipitation,
                                    value = stringResource(
                                        R.string.percent_unit,
                                        (forecast.probabilityOfPrecipitation * 100).toInt()
                                    ),
                                    icon = Icons.Default.WaterDrop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForecastDetailScreenPreview() {
    MaterialTheme {
        ForecastDetailScreen(
            onUpClick = {},
            state = ViewState.Success(
                DailyForecast(
                    date = LocalDate.now(),
                    maxTemperature = 25,
                    minTemperature = 15,
                    description = "cloudy",
                    icon = "04d",
                    humidity = 65,
                    windSpeed = 5.5,
                    feelsLike = 27,
                    probabilityOfPrecipitation = 0.2,
                    summary = "Expect cloudy skies throughout the day with a chance of light rain in the afternoon.",
                    alerts = listOf(
                        WeatherAlert(
                            event = "Small Craft Advisory",
                            sender = "NWS Philadelphia",
                            description = "...SMALL CRAFT ADVISORY REMAINS IN EFFECT...",
                            startTime = ZonedDateTime.now(),
                            endTime = ZonedDateTime.now().plusHours(12)
                        )
                    )
                )
            )
        )
    }
}
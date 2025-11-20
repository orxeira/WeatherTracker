package gal.orxeira.weathertracker.feature_weather.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.ui.Dimensions
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ForecastListItem(
    forecast: DailyForecast,
    onClick: () -> Unit
) {
    val backgroundBrush = getWeatherGradient(forecast.icon)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimensions.CornerRadiusMedium))
            .background(backgroundBrush)
            .clickable(onClick = onClick)
            .padding(Dimensions.PaddingLarge)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = forecast.date.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(Modifier.height(Dimensions.PaddingSmall))
                Text(
                    text = forecast.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                AsyncImage(
                    model = stringResource(
                        gal.orxeira.weathertracker.feature_weather.R.string.icon_url_small,
                        forecast.icon
                    ),
                    contentDescription = forecast.description,
                    modifier = Modifier.size(Dimensions.IconSizeLarge)
                )
                Text(
                    text = "${forecast.maxTemperature}° / ${forecast.minTemperature}°",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}

private fun getWeatherGradient(icon: String): Brush {
    return when {
        icon.startsWith("01") -> // Clear sky (day and night)
            Brush.linearGradient(listOf(Color(0xFFFDC830), Color(0xFFF37335)))

        icon.startsWith("02") || icon.startsWith("03") || icon.startsWith("04") -> // All clouds
            Brush.linearGradient(listOf(Color(0xFF606C88), Color(0xFF3F4C6B)))

        icon.startsWith("09") || icon.startsWith("10") -> // All rain
            Brush.linearGradient(listOf(Color(0xFF005AA7), Color(0xFFFFFDE4)))

        icon.startsWith("13") -> // Snow
            Brush.linearGradient(listOf(Color(0xFFE6DADA), Color(0xFF274046)))

        icon.startsWith("11") -> // Thunderstorm
            Brush.linearGradient(listOf(Color(0xFF141E30), Color(0xFF243B55)))

        icon.startsWith("50") -> // Mist, fog, etc.
            Brush.linearGradient(listOf(Color(0xFFB0B0B0), Color(0xFF808080)))

        else -> // Default gradient
            Brush.linearGradient(listOf(Color(0xFF00c6ff), Color(0xFF0072ff)))
    }
}

@Preview(showBackground = true, name = "Sunny Item")
@Composable
private fun ForecastListItemSunnyPreview() {
    MaterialTheme {
        ForecastListItem(
            forecast = DailyForecast(
                date = LocalDate.now(),
                maxTemperature = 25,
                minTemperature = 15,
                description = "clear sky",
                summary = "Clear skies all day",
                humidity = 40,
                windSpeed = 5.5,
                probabilityOfPrecipitation = 0.0,
                feelsLike = 24,
                icon = "01d",
                alerts = emptyList(),
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Rainy Item")
@Composable
private fun ForecastListItemRainyPreview() {
    MaterialTheme {
        ForecastListItem(
            forecast = DailyForecast(
                date = LocalDate.now().plusDays(2),
                maxTemperature = 18,
                minTemperature = 12,
                description = "light rain",
                summary = "Constant rain, expect showers",
                humidity = 85,
                windSpeed = 12.0,
                probabilityOfPrecipitation = 0.9,
                feelsLike = 17,
                icon = "10d",
                alerts = emptyList()
            ),
            onClick = {}
        )
    }
}
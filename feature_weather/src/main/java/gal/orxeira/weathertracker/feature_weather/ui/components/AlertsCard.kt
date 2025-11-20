package gal.orxeira.weathertracker.feature_weather.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import gal.orxeira.weathertracker.core.model.WeatherAlert
import gal.orxeira.weathertracker.core.ui.Dimensions
import gal.orxeira.weathertracker.feature_weather.R
import java.time.ZonedDateTime

@Composable
fun AlertsCard(alerts: List<WeatherAlert>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(Dimensions.PaddingLarge)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(modifier = Modifier.padding(start = Dimensions.PaddingMedium))
                Text(
                    text = stringResource(R.string.weather_alerts_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(modifier = Modifier.height(Dimensions.PaddingMedium))
            alerts.forEachIndexed { index, alert ->
                Text(text = alert.event, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(text = stringResource(R.string.alert_sender_prefix, alert.sender), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(modifier = Modifier.height(Dimensions.PaddingSmall))
                Text(text = alert.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                
                if (index < alerts.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = Dimensions.PaddingMedium), color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlertsCardPreview() {
    MaterialTheme {
        AlertsCard(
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
    }
}

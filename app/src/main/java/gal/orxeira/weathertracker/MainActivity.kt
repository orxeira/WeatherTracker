package gal.orxeira.weathertracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import gal.orxeira.weathertracker.feature_weather.ui.detail.ForecastDetailRoute
import gal.orxeira.weathertracker.feature_weather.ui.forecast.ForecastRoute
import gal.orxeira.weathertracker.ui.theme.WeatherTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherTrackerTheme {
                WeatherTrackerApp()
            }
        }
    }
}

@Composable
fun WeatherTrackerApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "forecast") {
        composable("forecast") {
            ForecastRoute(
                appName = R.string.app_name,
                onForecastClick = { date ->
                    navController.navigate("detail/$date")
                }
            )
        }
        composable("detail/{date}") {
            ForecastDetailRoute(
                onUpClick = { navController.popBackStack() }
            )
        }
    }
}

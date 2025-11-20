package gal.orxeira.weathertracker.data.network

import gal.orxeira.weathertracker.data.BuildConfig
import gal.orxeira.weathertracker.data.network.dto.OneCallResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object KtorClientFactory {

    fun create(): HttpClient {
        return HttpClient(CIO) {
            defaultRequest {
                url("https://api.openweathermap.org/data/3.0/")
            }

            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }

            if (BuildConfig.DEBUG) {
                install(Logging) {
                    logger = Logger.ANDROID
                    level = LogLevel.ALL
                }
            }
        }
    }
}

class ApiService(private val client: HttpClient) {

    private val apiKey = BuildConfig.OPENWEATHER_API_KEY

    suspend fun getWeather(lat: Double, lon: Double): OneCallResponse {
        return client.get("onecall") {
            parameter("lat", lat)
            parameter("lon", lon)
            parameter("appid", apiKey)
            parameter("units", "metric")
            parameter("exclude", "current,minutely,hourly,alerts")
        }.body()
    }
}

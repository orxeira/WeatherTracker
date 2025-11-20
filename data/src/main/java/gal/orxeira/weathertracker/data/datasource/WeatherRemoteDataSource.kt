package gal.orxeira.weathertracker.data.datasource

import gal.orxeira.weathertracker.data.network.dto.OneCallResponse

interface WeatherRemoteDataSource {
    suspend fun getWeather(lat: Double, lon: Double): OneCallResponse
}
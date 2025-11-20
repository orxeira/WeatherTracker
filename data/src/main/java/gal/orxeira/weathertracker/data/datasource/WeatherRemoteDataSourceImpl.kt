package gal.orxeira.weathertracker.data.datasource

import gal.orxeira.weathertracker.data.network.ApiService
import gal.orxeira.weathertracker.data.network.dto.OneCallResponse

class WeatherRemoteDataSourceImpl(
    private val apiService: ApiService
) : WeatherRemoteDataSource {

    override suspend fun getWeather(lat: Double, lon: Double): OneCallResponse {
        return apiService.getWeather(lat, lon)
    }
}
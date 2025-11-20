package gal.orxeira.weathertracker.data.di

import androidx.room.Room
import gal.orxeira.weathertracker.core.provider.LocationProvider
import gal.orxeira.weathertracker.core.repository.WeatherRepository
import gal.orxeira.weathertracker.data.database.AppDatabase
import gal.orxeira.weathertracker.data.datasource.WeatherLocalDataSource
import gal.orxeira.weathertracker.data.datasource.WeatherLocalDataSourceImpl
import gal.orxeira.weathertracker.data.datasource.WeatherRemoteDataSource
import gal.orxeira.weathertracker.data.datasource.WeatherRemoteDataSourceImpl
import gal.orxeira.weathertracker.data.network.ApiService
import gal.orxeira.weathertracker.data.network.KtorClientFactory
import gal.orxeira.weathertracker.data.provider.FakeLocationProvider
import gal.orxeira.weathertracker.data.repository.NetworkWeatherRepository
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val dataModule = module {
    // Repository
    single<WeatherRepository> { NetworkWeatherRepository(get(), get(), get()) }

    // DataSources
    single<WeatherLocalDataSource> { WeatherLocalDataSourceImpl(get()) }
    single<WeatherRemoteDataSource> { WeatherRemoteDataSourceImpl(get()) }

    // Providers
    single<LocationProvider> { FakeLocationProvider() }

    // Network
    single { KtorClientFactory.create() }
    single { ApiService(get()) }

    // Database
    single {
        Room.databaseBuilder(
            androidApplication(),
            AppDatabase::class.java, "weather-tracker-db"
        )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }
    single { get<AppDatabase>().forecastDao() }
}
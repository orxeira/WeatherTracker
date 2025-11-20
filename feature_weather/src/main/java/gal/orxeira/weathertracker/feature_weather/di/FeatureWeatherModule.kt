package gal.orxeira.weathertracker.feature_weather.di

import gal.orxeira.weathertracker.feature_weather.ui.detail.ForecastDetailViewModel
import gal.orxeira.weathertracker.feature_weather.ui.forecast.ForecastViewModel
import org.koin.core.module.dsl.*
import org.koin.dsl.module

val featureWeatherModule = module {
    viewModelOf(::ForecastViewModel)
    viewModelOf(::ForecastDetailViewModel)
}
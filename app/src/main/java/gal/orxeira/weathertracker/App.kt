package gal.orxeira.weathertracker

import android.app.Application
import gal.orxeira.weathertracker.data.di.dataModule
import gal.orxeira.weathertracker.feature_weather.di.featureWeatherModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(
                dataModule,
                featureWeatherModule
            )
        }
    }
}
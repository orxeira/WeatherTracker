package gal.orxeira.weathertracker.feature_weather.ui.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gal.orxeira.weathertracker.core.ui.ViewState
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class ForecastViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _forecastState = MutableStateFlow<ViewState<List<DailyForecast>>>(ViewState.Loading)
    val forecastState = _forecastState.asStateFlow()

    init {
        loadForecast()
    }

    fun loadForecast() {
        viewModelScope.launch {
            repository.get7DayForecast()
                .onStart { _forecastState.value = ViewState.Loading }
                .catch { e -> _forecastState.value = ViewState.Error(e.message ?: "An unknown error occurred") }
                .collect { forecastList ->
                    _forecastState.value = ViewState.Success(forecastList)
                }
        }
    }
}
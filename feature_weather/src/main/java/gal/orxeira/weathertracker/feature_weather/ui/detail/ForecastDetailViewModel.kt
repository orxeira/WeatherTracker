package gal.orxeira.weathertracker.feature_weather.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gal.orxeira.weathertracker.core.model.DailyForecast
import gal.orxeira.weathertracker.core.repository.WeatherRepository
import gal.orxeira.weathertracker.core.ui.ViewState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class ForecastDetailViewModel(
    private val repository: WeatherRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _detailState = MutableStateFlow<ViewState<DailyForecast>>(ViewState.Loading)
    val detailState = _detailState.asStateFlow()

    private val date: String = savedStateHandle.get<String>("date")
        ?: throw IllegalArgumentException("Date not provided to detail screen")

    init {
        loadForecastDetail()
    }

    private fun loadForecastDetail() {
        viewModelScope.launch {
            repository.getForecastForDay(date)
                .onStart { _detailState.value = ViewState.Loading }
                .catch { e ->
                    _detailState.value = ViewState.Error(e.message ?: "An unknown error occurred")
                }
                .collect { forecast ->
                    _detailState.value = ViewState.Success(forecast)
                }
        }
    }
}
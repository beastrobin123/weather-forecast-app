package com.example.weatherforecastapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherforecastapp.data.local.WeatherEntity
import com.example.weatherforecastapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class WeatherUiState {
    object Idle : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val forecasts: List<WeatherEntity>) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _currentCity = MutableStateFlow("")
    val currentCity: StateFlow<String> = _currentCity.asStateFlow()

    init {
        loadLastForecast()
    }

    private fun loadLastForecast() {
        viewModelScope.launch {
            repository.getLatestForecast().collect { forecasts ->
                if (forecasts.isNotEmpty()) {
                    _currentCity.value = forecasts.first().cityName
                    _uiState.value = WeatherUiState.Success(forecasts)
                }
            }
        }
    }

    fun fetchWeather(cityName: String) {
        if (cityName.isBlank()) {
            _uiState.value = WeatherUiState.Error("Please enter a city name")
            return
        }

        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            _currentCity.value = cityName

            val result = repository.fetchAndSaveWeather(cityName)

            result.onSuccess { forecasts ->
                // Observe local database for updates
                repository.getLocalWeather(cityName).collect {
                    _uiState.value = WeatherUiState.Success(it)
                }
            }.onFailure { exception ->
                // Try to load from local database (offline mode)
                repository.getLocalWeather(cityName).first().let { localData ->
                    if (localData.isNotEmpty()) {
                        _uiState.value = WeatherUiState.Success(localData)
                    } else {
                        _uiState.value = WeatherUiState.Error(
                            exception.message ?: "Failed to fetch weather"
                        )
                    }
                }
            }
        }
    }
}

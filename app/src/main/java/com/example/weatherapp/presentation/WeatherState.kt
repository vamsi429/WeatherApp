package com.example.weatherapp.presentation

import com.example.weatherapp.domain.model.WeatherInfo

data class WeatherState(
    val weatherInfo: WeatherInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val locationName: String? = null,
    val searchResults: List<com.example.weatherapp.domain.repository.LocationInfo> = emptyList(),
    val isSearchLoading: Boolean = false
)

package com.example.weatherapp.domain.repository

import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.util.Resource

interface WeatherRepository {
    suspend fun getWeatherData(lat: Double, long: Double): Resource<WeatherInfo>
    suspend fun getCoordinates(city: String): Resource<List<LocationInfo>>
}

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val country: String?
)

package com.example.weatherapp.domain.model

data class WeatherInfo(
    val currentTemperature: Double,
    val weatherCondition: String,
    val weatherCode: Int,
    val windSpeed: Double,
    val humidity: Int,
    val pressure: Double,
    val dailyForecast: List<DailyForecast>
)

data class DailyForecast(
    val time: String,
    val maxTemp: Double,
    val minTemp: Double,
    val weatherCondition: String,
    val weatherCode: Int
)

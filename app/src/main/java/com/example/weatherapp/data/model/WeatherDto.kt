package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class WeatherDto(
    @SerializedName("current")
    val current: CurrentWeatherDto,
    @SerializedName("daily")
    val daily: DailyWeatherDto
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m")
    val temperature: Double,
    @SerializedName("weather_code")
    val weatherCode: Int,
    @SerializedName("wind_speed_10m")
    val windSpeed: Double,
    @SerializedName("relative_humidity_2m")
    val humidity: Int,
    @SerializedName("pressure_msl")
    val pressure: Double
)

data class DailyWeatherDto(
    @SerializedName("time")
    val time: List<String>,
    @SerializedName("weather_code")
    val weatherCodes: List<Int>,
    @SerializedName("temperature_2m_max")
    val maxTemperatures: List<Double>,
    @SerializedName("temperature_2m_min")
    val minTemperatures: List<Double>
)

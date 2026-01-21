package com.example.weatherapp.data.mappers

import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.domain.model.DailyForecast
import com.example.weatherapp.domain.model.WeatherInfo
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Extension function to convert WeatherInfo to WeatherEntity for caching
 */
fun WeatherInfo.toEntity(
    latitude: Double,
    longitude: Double,
    locationName: String?
): WeatherEntity {
    val gson = Gson()
    val dailyForecastJson = gson.toJson(dailyForecast)

    return WeatherEntity(
        locationKey = WeatherEntity.createLocationKey(latitude, longitude),
        latitude = latitude,
        longitude = longitude,
        locationName = locationName,
        currentTemperature = currentTemperature,
        weatherCondition = weatherCondition,
        weatherCode = weatherCode,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        dailyForecastJson = dailyForecastJson,
        timestamp = System.currentTimeMillis(),
        expiresAt = System.currentTimeMillis() + WeatherEntity.CACHE_VALIDITY_MS
    )
}

/**
 * Extension function to convert WeatherEntity to WeatherInfo
 */
fun WeatherEntity.toWeatherInfo(): WeatherInfo {
    val gson = Gson()
    val type = object : TypeToken<List<DailyForecast>>() {}.type
    val dailyForecastList: List<DailyForecast> = gson.fromJson(dailyForecastJson, type)

    return WeatherInfo(
        currentTemperature = currentTemperature,
        weatherCondition = weatherCondition,
        weatherCode = weatherCode,
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure,
        dailyForecast = dailyForecastList
    )
}

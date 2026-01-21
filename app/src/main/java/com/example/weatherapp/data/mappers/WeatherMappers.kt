package com.example.weatherapp.data.mappers

import com.example.weatherapp.data.model.WeatherDto
import com.example.weatherapp.domain.model.DailyForecast
import com.example.weatherapp.domain.model.WeatherInfo
import java.time.LocalDate

fun WeatherDto.toWeatherInfo(): WeatherInfo {
    val today = LocalDate.now()

    val dailyData = daily.time.mapIndexed { index, time ->
        DailyForecast(
            time = time,
            maxTemp = daily.maxTemperatures[index],
            minTemp = daily.minTemperatures[index],
            weatherCondition = parseWeatherCode(daily.weatherCodes[index]),
            weatherCode = daily.weatherCodes[index]
        )
    }.filter { forecast ->
        LocalDate.parse(forecast.time) >= today
    }.take(10)

    return WeatherInfo(
        currentTemperature = current.temperature,
        weatherCondition = parseWeatherCode(current.weatherCode),
        weatherCode = current.weatherCode,
        windSpeed = current.windSpeed,
        humidity = current.humidity,
        pressure = current.pressure,
        dailyForecast = dailyData
    )
}

fun parseWeatherCode(code: Int): String {
    return when(code) {
        0 -> "Clear sky"
        1, 2, 3 -> "Mainly clear, partly cloudy, and overcast"
        45, 48 -> "Fog and depositing rime fog"
        51, 53, 55 -> "Drizzle: Light, moderate, and dense intensity"
        56, 57 -> "Freezing Drizzle: Light and dense intensity"
        61, 63, 65 -> "Rain: Slight, moderate and heavy intensity"
        66, 67 -> "Freezing Rain: Light and heavy intensity"
        71, 73, 75 -> "Snow fall: Slight, moderate, and heavy intensity"
        77 -> "Snow grains"
        80, 81, 82 -> "Rain showers: Slight, moderate, and violent"
        85, 86 -> "Snow showers slight and heavy"
        95 -> "Thunderstorm: Slight or moderate"
        96, 99 -> "Thunderstorm with slight and heavy hail"
        else -> "Unknown"
    }
}

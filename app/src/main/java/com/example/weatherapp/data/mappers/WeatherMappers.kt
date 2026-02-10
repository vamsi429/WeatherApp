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
        0 -> "Clear Sky"
        1 -> "Mainly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        45 -> "Foggy"
        48 -> "Rime Fog"
        51 -> "Light Drizzle"
        53 -> "Moderate Drizzle"
        55 -> "Dense Drizzle"
        56 -> "Light Freezing Drizzle"
        57 -> "Dense Freezing Drizzle"
        61 -> "Light Rain"
        63 -> "Moderate Rain"
        65 -> "Heavy Rain"
        66 -> "Light Freezing Rain"
        67 -> "Heavy Freezing Rain"
        71 -> "Light Snow"
        73 -> "Moderate Snow"
        75 -> "Heavy Snow"
        77 -> "Snow Grains"
        80 -> "Light Showers"
        81 -> "Moderate Showers"
        82 -> "Violent Showers"
        85 -> "Light Snow Showers"
        86 -> "Heavy Snow Showers"
        95 -> "Thunderstorm"
        96 -> "Thunderstorm with Hail"
        99 -> "Severe Thunderstorm"
        else -> "Unknown"
    }
}

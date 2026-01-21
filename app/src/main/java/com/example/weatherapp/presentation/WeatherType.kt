package com.example.weatherapp.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class WeatherType(
    val weatherDesc: String,
    val iconRes: ImageVector
) {
    object ClearSky : WeatherType(
        weatherDesc = "Clear sky",
        iconRes = Icons.Filled.Star // Fallback for WbSunny
    )
    object MainlyClear : WeatherType(
        weatherDesc = "Mainly clear",
        iconRes = Icons.Filled.Info // Fallback for Cloud
    )
    object PartlyCloudy : WeatherType(
        weatherDesc = "Partly cloudy",
        iconRes = Icons.Filled.Info // Fallback for CloudQueue
    )
    object Overcast : WeatherType(
        weatherDesc = "Overcast",
        iconRes = Icons.Filled.Info // Fallback for Cloud
    )
    object Foggy : WeatherType(
        weatherDesc = "Foggy",
        iconRes = Icons.Filled.Info // Fallback for Cloud
    )
    object DepositingRimeFog : WeatherType(
        weatherDesc = "Depositing rime fog",
        iconRes = Icons.Filled.Info // Fallback for Cloud
    )
    object LightDrizzle : WeatherType(
        weatherDesc = "Light drizzle",
        iconRes = Icons.Filled.Menu // Fallback for Grain (Rain)
    )
    object ModerateDrizzle : WeatherType(
        weatherDesc = "Moderate drizzle",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object DenseDrizzle : WeatherType(
        weatherDesc = "Dense drizzle",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object LightFreezingDrizzle : WeatherType(
        weatherDesc = "Slight freezing drizzle",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit (Snow/Ice)
    )
    object DenseFreezingDrizzle : WeatherType(
        weatherDesc = "Dense freezing drizzle",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object SlightRain : WeatherType(
        weatherDesc = "Slight rain",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object ModerateRain : WeatherType(
        weatherDesc = "Rainy",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object HeavyRain : WeatherType(
        weatherDesc = "Heavy rain",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object HeavyFreezingRain : WeatherType(
        weatherDesc = "Heavy freezing rain",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object SlightSnowFall : WeatherType(
        weatherDesc = "Slight snow fall",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object ModerateSnowFall : WeatherType(
        weatherDesc = "Moderate snow fall",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object HeavySnowFall : WeatherType(
        weatherDesc = "Heavy snow fall",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object SnowGrains : WeatherType(
        weatherDesc = "Snow grains",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object SlightRainShowers : WeatherType(
        weatherDesc = "Slight rain showers",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object ModerateRainShowers : WeatherType(
        weatherDesc = "Moderate rain showers",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object ViolentRainShowers : WeatherType(
        weatherDesc = "Violent rain showers",
        iconRes = Icons.Filled.Menu // Fallback for Grain
    )
    object SlightSnowShowers : WeatherType(
        weatherDesc = "Light snow showers",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object HeavySnowShowers : WeatherType(
        weatherDesc = "Heavy snow showers",
        iconRes = Icons.Filled.Settings // Fallback for AcUnit
    )
    object ModerateThunderstorm : WeatherType(
        weatherDesc = "Moderate thunderstorm",
        iconRes = Icons.Filled.Warning // Fallback for Thunderstorm
    )
    object SlightHailThunderstorm : WeatherType(
        weatherDesc = "Thunderstorm with slight hail",
        iconRes = Icons.Filled.Warning // Fallback for Thunderstorm
    )
    object HeavyHailThunderstorm : WeatherType(
        weatherDesc = "Thunderstorm with heavy hail",
        iconRes = Icons.Filled.Warning // Fallback for Thunderstorm
    )

    companion object {
        fun fromWMO(code: Int): WeatherType {
            return when(code) {
                0 -> ClearSky
                1 -> MainlyClear
                2 -> PartlyCloudy
                3 -> Overcast
                45 -> Foggy
                48 -> DepositingRimeFog
                51 -> LightDrizzle
                53 -> ModerateDrizzle
                55 -> DenseDrizzle
                56 -> LightFreezingDrizzle
                57 -> DenseFreezingDrizzle
                61 -> SlightRain
                63 -> ModerateRain
                65 -> HeavyRain
                66 -> LightFreezingDrizzle
                67 -> HeavyFreezingRain
                71 -> SlightSnowFall
                73 -> ModerateSnowFall
                75 -> HeavySnowFall
                77 -> SnowGrains
                80 -> SlightRainShowers
                81 -> ModerateRainShowers
                82 -> ViolentRainShowers
                85 -> SlightSnowShowers
                86 -> HeavySnowShowers
                95 -> ModerateThunderstorm
                96 -> SlightHailThunderstorm
                99 -> HeavyHailThunderstorm
                else -> ClearSky
            }
        }
    }
}

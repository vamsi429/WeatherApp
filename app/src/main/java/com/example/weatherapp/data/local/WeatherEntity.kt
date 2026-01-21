package com.example.weatherapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for caching weather data locally
 */
@Entity(tableName = "weather_cache")
data class WeatherEntity(
    @PrimaryKey
    val locationKey: String, // Format: "lat_long" (e.g., "40.7128_-74.0060")
    val latitude: Double,
    val longitude: Double,
    val locationName: String?,
    val currentTemperature: Double,
    val weatherCondition: String,
    val weatherCode: Int,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val dailyForecastJson: String, // Serialized JSON of daily forecast
    val timestamp: Long, // When this data was cached
    val expiresAt: Long // When this cache should be considered stale
) {
    companion object {
        // Cache validity period: 30 minutes
        const val CACHE_VALIDITY_MS = 30 * 60 * 1000L

        fun createLocationKey(lat: Double, long: Double): String {
            return "${lat}_${long}"
        }
    }

    fun isExpired(): Boolean = System.currentTimeMillis() > expiresAt
}

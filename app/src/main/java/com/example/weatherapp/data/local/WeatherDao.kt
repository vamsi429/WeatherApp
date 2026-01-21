package com.example.weatherapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Data Access Object for weather cache operations
 */
@Dao
interface WeatherDao {

    @Query("SELECT * FROM weather_cache WHERE locationKey = :locationKey LIMIT 1")
    suspend fun getWeatherByLocation(locationKey: String): WeatherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherEntity)

    @Query("DELETE FROM weather_cache WHERE expiresAt < :currentTime")
    suspend fun deleteExpiredCache(currentTime: Long = System.currentTimeMillis())

    @Query("DELETE FROM weather_cache")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM weather_cache")
    suspend fun getCacheSize(): Int
}

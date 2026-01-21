package com.example.weatherapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Room database for caching weather data
 */
@Database(
    entities = [WeatherEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {

    abstract fun weatherDao(): WeatherDao

    companion object {
        const val DATABASE_NAME = "weather_db"
    }
}

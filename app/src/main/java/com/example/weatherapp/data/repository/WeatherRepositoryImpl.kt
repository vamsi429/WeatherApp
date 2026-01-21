package com.example.weatherapp.data.repository

import com.example.weatherapp.data.local.WeatherDao
import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.data.mappers.toEntity
import com.example.weatherapp.data.mappers.toWeatherInfo
import com.example.weatherapp.data.remote.GeocodingApi
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.domain.model.WeatherInfo
import com.example.weatherapp.domain.repository.LocationInfo
import com.example.weatherapp.domain.repository.WeatherRepository
import com.example.weatherapp.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val weatherApi: WeatherApi,
    private val geocodingApi: GeocodingApi,
    private val weatherDao: WeatherDao
) : WeatherRepository {

    override suspend fun getWeatherData(lat: Double, long: Double): Resource<WeatherInfo> {
        return withContext(Dispatchers.IO) {
            try {
                val locationKey = WeatherEntity.createLocationKey(lat, long)

                // First, try to get from cache
                val cachedWeather = weatherDao.getWeatherByLocation(locationKey)
                if (cachedWeather != null && !cachedWeather.isExpired()) {
                    Timber.d("Using cached weather data for $locationKey")
                    return@withContext Resource.Success(data = cachedWeather.toWeatherInfo())
                }

                // Cache miss or expired - fetch from API
                Timber.d("Fetching fresh weather data from API for lat=$lat, long=$long")
                val weatherData = weatherApi.getWeatherData(
                    lat = lat,
                    long = long
                ).toWeatherInfo()

                // Cache the fresh data
                val weatherEntity = weatherData.toEntity(
                    latitude = lat,
                    longitude = long,
                    locationName = cachedWeather?.locationName
                )
                weatherDao.insertWeather(weatherEntity)

                // Clean up expired cache entries
                weatherDao.deleteExpiredCache()

                Resource.Success(data = weatherData)
            } catch (e: Exception) {
                Timber.e(e, "Error fetching weather data for lat=$lat, long=$long")

                // Try to return stale cache as fallback
                val locationKey = WeatherEntity.createLocationKey(lat, long)
                val staleCache = weatherDao.getWeatherByLocation(locationKey)
                if (staleCache != null) {
                    Timber.w("Returning stale cache data due to API error")
                    return@withContext Resource.Success(data = staleCache.toWeatherInfo())
                }

                Resource.Error(e.message ?: "An unknown error occurred.")
            }
        }
    }

    override suspend fun getCoordinates(city: String): Resource<List<LocationInfo>> {
        return try {
            val searchResult = geocodingApi.searchLocations(city)
            Resource.Success(
                data = searchResult.results.map {
                    LocationInfo(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        name = it.name,
                        country = it.country
                    )
                }
            )
        } catch(e: Exception) {
            Timber.e(e, "Error searching for city: $city")
            Resource.Error(e.message ?: "An unknown error occurred.")
        }
    }
}
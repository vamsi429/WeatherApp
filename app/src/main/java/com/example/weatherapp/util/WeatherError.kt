package com.example.weatherapp.util

/**
 * Sealed class representing different types of errors that can occur in the WeatherApp.
 * This provides better error categorization and handling compared to generic exceptions.
 */
sealed class WeatherError {

    /**
     * Network-related errors such as no internet connection, timeout, etc.
     */
    data class NetworkError(val message: String) : WeatherError()

    /**
     * Location-related errors such as GPS disabled, location permissions denied
     */
    data class LocationError(val message: String) : WeatherError()

    /**
     * API-specific errors with HTTP status codes
     */
    data class ApiError(val code: Int, val message: String) : WeatherError()

    /**
     * Error when no data is available (e.g., empty cache, no results)
     */
    data object NoDataError : WeatherError()

    /**
     * Error when location permission is denied by the user
     */
    data object PermissionDenied : WeatherError()

    /**
     * Error when search query is invalid
     */
    data class InvalidSearchQuery(val reason: String) : WeatherError()

    /**
     * Unknown or unexpected errors
     */
    data class UnknownError(val message: String) : WeatherError()

    /**
     * Convert WeatherError to a user-friendly message
     */
    fun toMessage(): String = when (this) {
        is NetworkError -> "Network error: $message"
        is LocationError -> "Location error: $message"
        is ApiError -> "API error ($code): $message"
        NoDataError -> "No data available"
        PermissionDenied -> "Location permission is required to get weather data"
        is InvalidSearchQuery -> "Invalid search: $reason"
        is UnknownError -> "An unexpected error occurred: $message"
    }
}

package com.example.weatherapp.data.model

data class LocationSearchDto(
    val results: List<LocationSearchResultDto>
)

data class LocationSearchResultDto(
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val country: String?
)

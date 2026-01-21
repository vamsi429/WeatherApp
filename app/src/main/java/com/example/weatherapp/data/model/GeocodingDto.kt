package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class GeocodingDto(
    @SerializedName("results")
    val results: List<GeocodingResultDto>?
)

data class GeocodingResultDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("country")
    val country: String?
)

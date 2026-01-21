package com.example.weatherapp.data.remote

import com.example.weatherapp.data.model.LocationSearchDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApi {

    @GET("v1/search")
    suspend fun searchLocations(
        @Query("name") query: String
    ): LocationSearchDto
}

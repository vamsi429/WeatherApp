package com.example.weatherapp.domain.use_case

import com.example.weatherapp.domain.repository.LocationInfo
import com.example.weatherapp.domain.repository.WeatherRepository
import com.example.weatherapp.util.Resource
import javax.inject.Inject

class SearchLocationUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): Resource<List<LocationInfo>> {
        if (query.isBlank()) {
            return Resource.Success(emptyList())
        }
        return repository.getCoordinates(query)
    }
}

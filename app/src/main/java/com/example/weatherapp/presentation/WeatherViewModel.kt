package com.example.weatherapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.domain.location.LocationTracker
import com.example.weatherapp.domain.repository.LocationInfo
import com.example.weatherapp.domain.use_case.GetWeatherUseCase
import com.example.weatherapp.domain.use_case.SearchLocationUseCase
import com.example.weatherapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val searchLocationUseCase: SearchLocationUseCase,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherState())
    val state: StateFlow<WeatherState> = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val searchCache = mutableMapOf<String, List<LocationInfo>>()

    init {
        // Setup search debouncing
        _searchQuery
            .debounce(500)
            .filter { it.length >= 3 }
            .distinctUntilChanged()
            .onEach { query ->
                performSearch(query)
            }
            .launchIn(viewModelScope)
    }

    fun loadWeatherInfo() {
        viewModelScope.launch {
            _state.update { it.copy(
                isLoading = true,
                error = null
            ) }
            locationTracker.getCurrentLocation()?.let { location ->
                fetchWeather(location.latitude, location.longitude)
            } ?: run {
                _state.update { it.copy(
                    isLoading = false,
                    error = "Couldn't retrieve location. Make sure to grant permission and enable GPS."
                ) }
                Timber.w("Failed to retrieve location")
            }
        }
    }

    fun searchWeather(query: String) {
        _searchQuery.value = query
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            val normalizedQuery = query.trim().lowercase()

            // Return cached results if available
            searchCache[normalizedQuery]?.let { cached ->
                _state.update { it.copy(
                    searchResults = cached,
                    isSearchLoading = false,
                    error = null
                ) }
                return@launch
            }

            _state.update { it.copy(
                isSearchLoading = true,
                error = null
            ) }
            when (val result = searchLocationUseCase(query)) {
                is Resource.Success -> {
                    val results = result.data ?: emptyList()
                    searchCache[normalizedQuery] = results
                    _state.update { it.copy(
                        searchResults = results,
                        isSearchLoading = false,
                        error = null
                    ) }
                }
                is Resource.Error -> {
                    _state.update { it.copy(
                        isSearchLoading = false,
                        error = result.message
                    ) }
                    Timber.e("Search error for query '$query': ${result.message}")
                }
                is Resource.Loading -> {
                    _state.update { it.copy(
                        isSearchLoading = true
                    ) }
                }
            }
        }
    }

    fun onLocationSelected(location: LocationInfo) {
        viewModelScope.launch {
            _state.update { it.copy(
                isLoading = true,
                searchResults = emptyList(),
                locationName = location.name,
                error = null
            ) }
            _searchQuery.value = ""  // Clear search query
            fetchWeather(location.latitude, location.longitude)
        }
    }

    private suspend fun fetchWeather(lat: Double, long: Double) {
        when (val result = getWeatherUseCase(lat, long)) {
            is Resource.Success -> {
                _state.update { it.copy(
                    weatherInfo = result.data,
                    isLoading = false,
                    error = null
                ) }
            }
            is Resource.Error -> {
                _state.update { it.copy(
                    weatherInfo = null,
                    isLoading = false,
                    error = result.message
                ) }
                Timber.e("Error fetching weather for lat=$lat, long=$long: ${result.message}")
            }
            is Resource.Loading -> {
                _state.update { it.copy(
                    isLoading = true
                ) }
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _state.update { it.copy(
            searchResults = emptyList(),
            isSearchLoading = false,
            error = null
        ) }
    }
}

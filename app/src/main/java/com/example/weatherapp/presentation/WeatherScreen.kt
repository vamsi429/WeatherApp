package com.example.weatherapp.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherapp.presentation.components.WeatherIcon
import com.example.weatherapp.ui.theme.WeatherGradients
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val isDarkTheme = isSystemInDarkTheme()
    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()
    val weatherState by viewModel.state.collectAsStateWithLifecycle()

    // Derived states to reduce recompositions
    val hasSearchResults by remember { derivedStateOf { weatherState.searchResults.isNotEmpty() } }
    val showMainContent by remember { derivedStateOf {
        weatherState.searchResults.isEmpty() && !weatherState.isSearchLoading
    } }
    val showShimmer by remember { derivedStateOf {
        weatherState.isLoading && weatherState.weatherInfo == null
    } }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.loadWeatherInfo()
    }

    LaunchedEffect(key1 = true) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        )
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.isEmpty()) {
            viewModel.clearSearch()
        } else {
            viewModel.searchWeather(searchQuery)
        }
    }

    LaunchedEffect(weatherState.isLoading) {
        if (!weatherState.isLoading) {
            isRefreshing = false
        }
    }

    val backgroundGradient = remember(weatherState.weatherInfo?.weatherCode, isDarkTheme) {
        WeatherGradients.getGradientForWeather(
            weatherState.weatherInfo?.weatherCode ?: 0,
            isDarkTheme
        )
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            viewModel.loadWeatherInfo()
        },
        state = pullToRefreshState,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        focusManager.clearFocus()
                    }
            ) {
                // Theme-aware colors
                val searchBgAlpha = if (isDarkTheme) listOf(0.18f, 0.1f) else listOf(0.7f, 0.5f)
                val searchBorderAlpha = if (isDarkTheme) 0.2f else 0.6f
                val searchTextColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                val searchPlaceholderColor = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF64748B)
                val searchIconColor = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF475569)

                // Search Bar with glassmorphism
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = searchBgAlpha[0]),
                                        Color.White.copy(alpha = searchBgAlpha[1])
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = searchBorderAlpha),
                                shape = RoundedCornerShape(24.dp)
                            ),
                        placeholder = {
                            Text(
                                "Search city...",
                                color = searchPlaceholderColor,
                                fontWeight = FontWeight.Normal
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = searchTextColor,
                            focusedTextColor = searchTextColor,
                            unfocusedTextColor = searchTextColor,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                viewModel.searchWeather(searchQuery)
                                focusManager.clearFocus()
                            }
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = searchIconColor,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    viewModel.clearSearch()
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = searchIconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    )
                }

                // Search Loading
                AnimatedVisibility(
                    visible = weatherState.isSearchLoading,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = if (isDarkTheme) Color.White else Color(0xFF1E88E5),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Search Results colors
                val resultsBgAlpha = if (isDarkTheme) listOf(0.15f, 0.1f) else listOf(0.8f, 0.6f)
                val resultsBorderAlpha = if (isDarkTheme) 0.15f else 0.5f

                // Search Results
                AnimatedVisibility(
                    visible = hasSearchResults,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = resultsBgAlpha[0]),
                                        Color.White.copy(alpha = resultsBgAlpha[1])
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = resultsBorderAlpha),
                                shape = RoundedCornerShape(20.dp)
                            )
                    ) {
                        itemsIndexed(
                            items = weatherState.searchResults,
                            key = { _, location -> "${location.latitude}_${location.longitude}_${location.name}" }
                        ) { index, location ->
                            SearchResultItem(
                                locationName = location.name,
                                country = location.country ?: "",
                                onClick = {
                                    viewModel.onLocationSelected(location)
                                    searchQuery = ""
                                    focusManager.clearFocus()
                                },
                                showDivider = index < weatherState.searchResults.size - 1
                            )
                        }
                    }
                }

                // Main Weather Content with animated transition
                if (showMainContent) {
                    AnimatedContent(
                        targetState = showShimmer,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) togetherWith
                                    fadeOut(animationSpec = tween(300))
                        },
                        label = "weather_content"
                    ) { isShimmer ->
                        if (isShimmer) {
                            ShimmerLoadingContent()
                        } else {
                            weatherState.weatherInfo?.let { weatherInfo ->
                                // Compute temperature range once for all forecast items
                                val tempRange = remember(weatherInfo.dailyForecast) {
                                    val allMin = weatherInfo.dailyForecast.minOfOrNull { it.minTemp } ?: 0.0
                                    val allMax = weatherInfo.dailyForecast.maxOfOrNull { it.maxTemp } ?: 40.0
                                    allMin to allMax
                                }

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        bottom = 24.dp
                                    )
                                ) {
                                    // Weather Card
                                    item(key = "weather_card") {
                                        WeatherCard(state = weatherState)
                                    }

                                    // Forecast Header
                                    item(key = "forecast_header") {
                                        val forecastTextColor = if (isDarkTheme) Color.White.copy(alpha = 0.9f) else Color(0xFF1E293B)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarMonth,
                                                contentDescription = null,
                                                tint = forecastTextColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "10-Day Forecast",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = forecastTextColor
                                            )
                                        }
                                    }

                                    // Daily Forecast Items with stable keys
                                    itemsIndexed(
                                        items = weatherInfo.dailyForecast,
                                        key = { _, daily -> daily.time }
                                    ) { index, daily ->
                                        DailyForecastItem(
                                            daily = daily,
                                            isToday = index == 0,
                                            globalMinTemp = tempRange.first,
                                            globalMaxTemp = tempRange.second,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Error State with retry button
            weatherState.error?.let { error ->
                val errorCardBg = if (isDarkTheme) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.85f)
                val errorTextColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
                val errorTextSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else Color(0xFF64748B)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = errorCardBg
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(28.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Oops!",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = errorTextColor
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = error,
                                fontSize = 14.sp,
                                color = errorTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = { viewModel.loadWeatherInfo() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkTheme) Color.White.copy(alpha = 0.2f) else Color(0xFF1E88E5)
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Try Again",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(
    locationName: String,
    country: String,
    onClick: () -> Unit,
    showDivider: Boolean
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
    val textColorSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF64748B)
    val iconBgAlpha = if (isDarkTheme) listOf(0.2f, 0.1f) else listOf(0.3f, 0.15f)
    val iconBorderAlpha = if (isDarkTheme) 0.15f else 0.3f
    val dividerAlpha = if (isDarkTheme) 0.15f else 0.2f

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = iconBgAlpha[0]),
                                Color.White.copy(alpha = iconBgAlpha[1])
                            )
                        ),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = iconBorderAlpha),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isDarkTheme) Color.White.copy(alpha = 0.9f) else Color(0xFF1E88E5),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = locationName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.2.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = country,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = textColorSecondary,
                    letterSpacing = 0.1.sp
                )
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(0.5.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = dividerAlpha),
                                Color.White.copy(alpha = dividerAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun DailyForecastItem(
    daily: com.example.weatherapp.domain.model.DailyForecast,
    isToday: Boolean,
    globalMinTemp: Double,
    globalMaxTemp: Double,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
    val textColorSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF64748B)
    val bgAlphaToday = if (isDarkTheme) listOf(0.18f, 0.12f) else listOf(0.7f, 0.5f)
    val bgAlphaOther = if (isDarkTheme) listOf(0.1f, 0.06f) else listOf(0.5f, 0.35f)
    val borderAlphaToday = if (isDarkTheme) 0.25f else 0.6f
    val borderAlphaOther = if (isDarkTheme) 0.08f else 0.3f

    val date = remember(daily.time) { LocalDate.parse(daily.time) }
    val dayText = remember(daily.time, isToday) {
        if (isToday) "Today" else date.format(DateTimeFormatter.ofPattern("EEE"))
    }
    val dateText = remember(daily.time) {
        date.format(DateTimeFormatter.ofPattern("MMM d"))
    }

    // Temperature bar calculations
    val tempRange = globalMaxTemp - globalMinTemp
    val barStartFraction = if (tempRange > 0) ((daily.minTemp - globalMinTemp) / tempRange).toFloat() else 0f
    val barEndFraction = if (tempRange > 0) ((daily.maxTemp - globalMinTemp) / tempRange).toFloat() else 1f

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (isToday) listOf(
                        Color.White.copy(alpha = bgAlphaToday[0]),
                        Color.White.copy(alpha = bgAlphaToday[1])
                    ) else listOf(
                        Color.White.copy(alpha = bgAlphaOther[0]),
                        Color.White.copy(alpha = bgAlphaOther[1])
                    )
                )
            )
            .border(
                width = if (isToday) 1.dp else 0.5.dp,
                color = if (isToday) Color.White.copy(alpha = borderAlphaToday) else Color.White.copy(alpha = borderAlphaOther),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Day and Date
            Column(modifier = Modifier.width(56.dp)) {
                Text(
                    text = dayText,
                    fontSize = 14.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    letterSpacing = 0.3.sp
                )
                Text(
                    text = dateText,
                    fontSize = 11.sp,
                    color = textColorSecondary,
                    letterSpacing = 0.2.sp
                )
            }

            // Static Weather Icon (no animation - huge performance win)
            WeatherIcon(
                weatherCode = daily.weatherCode,
                modifier = Modifier.size(36.dp)
            )

            // Min temp
            Text(
                text = "${daily.minTemp.roundToInt()}°",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = textColorSecondary,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.End
            )

            // Temperature range bar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (isDarkTheme) Color.White.copy(alpha = 0.08f)
                        else Color.Black.copy(alpha = 0.06f)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barEndFraction)
                        .padding(start = (barStartFraction * 100).dp.coerceAtMost(80.dp))
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF60A5FA),
                                    Color(0xFF34D399),
                                    Color(0xFFFBBF24),
                                    Color(0xFFF87171)
                                ),
                                startX = 0f,
                                endX = 300f
                            )
                        )
                )
            }

            // Max temp
            Text(
                text = "${daily.maxTemp.roundToInt()}°",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun ShimmerLoadingContent() {
    val isDarkTheme = isSystemInDarkTheme()
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_progress"
    )

    val shimmerColors = if (isDarkTheme) {
        listOf(
            Color.White.copy(alpha = 0.1f),
            Color.White.copy(alpha = 0.2f),
            Color.White.copy(alpha = 0.4f),
            Color.White.copy(alpha = 0.2f),
            Color.White.copy(alpha = 0.1f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.3f),
            Color.White.copy(alpha = 0.5f),
            Color.White.copy(alpha = 0.8f),
            Color.White.copy(alpha = 0.5f),
            Color.White.copy(alpha = 0.3f)
        )
    }

    val shimmerBrush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(shimmerProgress * 1500f - 500f, shimmerProgress * 1500f - 500f),
        end = Offset(shimmerProgress * 1500f, shimmerProgress * 1500f)
    )

    val baseColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.4f)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.5f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Main weather card shimmer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(baseColor)
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .size(width = 80.dp, height = 80.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(shimmerBrush)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .width(130.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(shimmerBrush)
        )

        Spacer(modifier = Modifier.height(12.dp))

        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(baseColor)
                    .border(
                        width = 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shimmerBrush)
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(shimmerBrush)
                    )
                    Box(
                        modifier = Modifier
                            .width(70.dp)
                            .height(24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shimmerBrush)
                    )
                }
            }
        }
    }
}

private fun getShortCondition(code: Int): String {
    return when (code) {
        0 -> "Clear"
        in 1..3 -> "Cloudy"
        in 45..48 -> "Foggy"
        in 51..57 -> "Drizzle"
        in 61..67 -> "Rainy"
        in 71..77 -> "Snowy"
        in 80..82 -> "Showers"
        in 85..86 -> "Snow"
        in 95..99 -> "Storm"
        else -> "Unknown"
    }
}

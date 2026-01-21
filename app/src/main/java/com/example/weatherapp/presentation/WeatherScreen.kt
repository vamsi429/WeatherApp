package com.example.weatherapp.presentation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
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
import com.example.weatherapp.ui.theme.WeatherGradients
import com.example.weatherapp.ui.theme.getTemperatureColor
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

    // Trigger search in ViewModel (debouncing is handled there)
    LaunchedEffect(searchQuery) {
        if (searchQuery.isEmpty()) {
            viewModel.clearSearch()
        } else {
            viewModel.searchWeather(searchQuery)
        }
    }

    // Handle refresh completion
    LaunchedEffect(weatherState.isLoading) {
        if (!weatherState.isLoading) {
            isRefreshing = false
        }
    }

    // Get gradient based on current weather
    val backgroundGradient = weatherState.weatherInfo?.let {
        WeatherGradients.getGradientForWeather(it.weatherCode, isDarkTheme)
    } ?: WeatherGradients.getGradientForWeather(0, isDarkTheme)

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
                    visible = weatherState.searchResults.isNotEmpty(),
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
                        itemsIndexed(weatherState.searchResults) { index, location ->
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

                // Main Weather Content
                if (weatherState.searchResults.isEmpty() && !weatherState.isSearchLoading) {
                    if (weatherState.isLoading && weatherState.weatherInfo == null) {
                        // Shimmer Loading Effect
                        ShimmerLoadingContent()
                    } else {
                        weatherState.weatherInfo?.let { weatherInfo ->
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                // Weather Card
                                item {
                                    WeatherCard(state = weatherState)
                                }

                                // Forecast Header
                                item {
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

                                // Daily Forecast Items
                                itemsIndexed(weatherInfo.dailyForecast) { index, daily ->
                                    DailyForecastItem(
                                        daily = daily,
                                        isToday = index == 0,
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

            // Error State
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
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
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
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
    val textColorSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.6f) else Color(0xFF64748B)
    val bgAlphaToday = if (isDarkTheme) listOf(0.18f, 0.12f) else listOf(0.7f, 0.5f)
    val bgAlphaOther = if (isDarkTheme) listOf(0.1f, 0.06f) else listOf(0.5f, 0.35f)
    val borderAlphaToday = if (isDarkTheme) 0.25f else 0.6f
    val borderAlphaOther = if (isDarkTheme) 0.08f else 0.3f

    val date = LocalDate.parse(daily.time)
    val dayText = if (isToday) "Today" else date.format(DateTimeFormatter.ofPattern("EEE"))
    val dateText = date.format(DateTimeFormatter.ofPattern("MMM d"))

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
            Column(modifier = Modifier.width(70.dp)) {
                Text(
                    text = dayText,
                    fontSize = 15.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    letterSpacing = 0.3.sp
                )
                Text(
                    text = dateText,
                    fontSize = 12.sp,
                    color = textColorSecondary,
                    letterSpacing = 0.2.sp
                )
            }

            // Weather Animation
            WeatherAnimation(
                weatherCode = daily.weatherCode,
                modifier = Modifier.size(42.dp)
            )

            // Weather Condition (shortened)
            Text(
                text = getShortCondition(daily.weatherCode),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = textColorSecondary,
                modifier = Modifier.width(60.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Temperature Range
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${daily.maxTemp.roundToInt()}°",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${daily.minTemp.roundToInt()}°",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColorSecondary
                )
            }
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
                // Location placeholder
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmerBrush)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Weather icon placeholder
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(shimmerBrush)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Temperature placeholder
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(shimmerBrush)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Condition placeholder
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Metrics row placeholder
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

        // Forecast header shimmer
        Box(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .width(130.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(shimmerBrush)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Forecast items shimmer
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

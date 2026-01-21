package com.example.weatherapp.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherapp.presentation.components.Cloudy
import com.example.weatherapp.presentation.components.Drizzle
import com.example.weatherapp.presentation.components.Foggy
import com.example.weatherapp.presentation.components.PartlyCloudy
import com.example.weatherapp.presentation.components.Rainy
import com.example.weatherapp.presentation.components.Snowy
import com.example.weatherapp.presentation.components.Sunny
import com.example.weatherapp.presentation.components.Thunderstorm
import com.example.weatherapp.ui.theme.getTemperatureColor
import kotlin.math.roundToInt

@Composable
fun WeatherCard(
    state: WeatherState,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
    val textColorSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF475569)
    val cardBgAlpha = if (isDarkTheme) listOf(0.2f, 0.08f) else listOf(0.7f, 0.5f)
    val borderAlpha = if (isDarkTheme) listOf(0.4f, 0.1f) else listOf(0.8f, 0.4f)

    state.weatherInfo?.let { data ->
        // Glassmorphism Card
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Background blur layer
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = cardBgAlpha[0]),
                                Color.White.copy(alpha = cardBgAlpha[1])
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = borderAlpha[0]),
                                Color.White.copy(alpha = borderAlpha[1])
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Location Name with icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF4CAF50), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.locationName ?: "Current Location",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Weather Animation - larger and centered
                Box(
                    modifier = Modifier
                        .size(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WeatherAnimation(
                        weatherCode = data.weatherCode,
                        modifier = Modifier.size(140.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Temperature
                Text(
                    text = "${data.currentTemperature.roundToInt()}°",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = (-2).sp
                )

                // Weather Condition
                Text(
                    text = data.weatherCondition,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColorSecondary,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Weather Data Row with glassmorphism cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WeatherMetricCard(
                        icon = Icons.Outlined.WaterDrop,
                        value = "${data.humidity}%",
                        label = "Humidity",
                        iconTint = if (isDarkTheme) Color(0xFF4FC3F7) else Color(0xFF0288D1),
                        isDarkTheme = isDarkTheme
                    )
                    WeatherMetricCard(
                        icon = Icons.Outlined.Air,
                        value = "${data.windSpeed.roundToInt()}",
                        label = "km/h",
                        iconTint = if (isDarkTheme) Color(0xFF81D4FA) else Color(0xFF0277BD),
                        isDarkTheme = isDarkTheme
                    )
                    WeatherMetricCard(
                        icon = Icons.Outlined.Compress,
                        value = "${data.pressure.roundToInt()}",
                        label = "hPa",
                        iconTint = if (isDarkTheme) Color(0xFFB39DDB) else Color(0xFF7B1FA2),
                        isDarkTheme = isDarkTheme
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherMetricCard(
    icon: ImageVector,
    value: String,
    label: String,
    iconTint: Color,
    isDarkTheme: Boolean = true,
    modifier: Modifier = Modifier
) {
    val textColor = if (isDarkTheme) Color.White else Color(0xFF1E293B)
    val textColorSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF64748B)
    val bgAlpha = if (isDarkTheme) listOf(0.15f, 0.08f) else listOf(0.6f, 0.4f)
    val borderAlpha = if (isDarkTheme) 0.15f else 0.5f

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = bgAlpha[0]),
                        Color.White.copy(alpha = bgAlpha[1])
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = borderAlpha),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = textColorSecondary,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun WeatherAnimation(weatherCode: Int, modifier: Modifier = Modifier) {
    when (weatherCode) {
        0 -> Sunny(modifier)
        in 1..2 -> PartlyCloudy(modifier)
        3 -> Cloudy(modifier)
        in 45..48 -> Foggy(modifier)
        in 51..57 -> Drizzle(modifier)
        in 61..67 -> Rainy(modifier)
        in 71..77 -> Snowy(modifier)
        in 80..82 -> Rainy(modifier)
        in 85..86 -> Snowy(modifier)
        in 95..99 -> Thunderstorm(modifier)
        else -> Sunny(modifier)
    }
}

@Composable
fun WeatherDataDisplay(
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = unit,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

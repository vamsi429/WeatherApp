package com.example.weatherapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    error = Error,
    onError = OnError
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    error = ErrorDark,
    onError = OnErrorDark
)

@Composable
fun WeatherAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insetsController = WindowInsetsControllerCompat(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Weather-based gradient provider
object WeatherGradients {
    @Composable
    fun getGradientForWeather(weatherCode: Int, isDarkTheme: Boolean = isSystemInDarkTheme()): Brush {
        return when (weatherCode) {
            0 -> if (isDarkTheme) sunnyGradientDark else sunnyGradient
            in 1..3 -> if (isDarkTheme) cloudyGradientDark else cloudyGradient
            in 45..48 -> if (isDarkTheme) foggyGradientDark else foggyGradient
            in 51..57 -> if (isDarkTheme) rainyGradientDark else rainyGradient
            in 61..67 -> if (isDarkTheme) rainyGradientDark else rainyGradient
            in 71..77 -> if (isDarkTheme) snowyGradientDark else snowyGradient
            in 80..82 -> if (isDarkTheme) rainyGradientDark else rainyGradient
            in 85..86 -> if (isDarkTheme) snowyGradientDark else snowyGradient
            in 95..99 -> if (isDarkTheme) thunderGradientDark else thunderGradient
            else -> if (isDarkTheme) sunnyGradientDark else sunnyGradient
        }
    }

    val sunnyGradient = Brush.verticalGradient(
        colors = listOf(SunnyGradientStart, SunnyGradientMiddle, SunnyGradientEnd)
    )

    val sunnyGradientDark = Brush.verticalGradient(
        colors = listOf(SunnyGradientStartDark, SunnyGradientMiddleDark, SunnyGradientEndDark)
    )

    val cloudyGradient = Brush.verticalGradient(
        colors = listOf(CloudyGradientStart, CloudyGradientMiddle, CloudyGradientEnd)
    )

    val cloudyGradientDark = Brush.verticalGradient(
        colors = listOf(CloudyGradientStartDark, CloudyGradientMiddleDark, CloudyGradientEndDark)
    )

    val rainyGradient = Brush.verticalGradient(
        colors = listOf(RainyGradientStart, RainyGradientMiddle, RainyGradientEnd)
    )

    val rainyGradientDark = Brush.verticalGradient(
        colors = listOf(RainyGradientStartDark, RainyGradientMiddleDark, RainyGradientEndDark)
    )

    val snowyGradient = Brush.verticalGradient(
        colors = listOf(SnowyGradientStart, SnowyGradientMiddle, SnowyGradientEnd)
    )

    val snowyGradientDark = Brush.verticalGradient(
        colors = listOf(SnowyGradientStartDark, SnowyGradientMiddleDark, SnowyGradientEndDark)
    )

    val thunderGradient = Brush.verticalGradient(
        colors = listOf(ThunderGradientStart, ThunderGradientMiddle, ThunderGradientEnd)
    )

    val thunderGradientDark = Brush.verticalGradient(
        colors = listOf(ThunderGradientStartDark, ThunderGradientMiddleDark, ThunderGradientEndDark)
    )

    val foggyGradient = Brush.verticalGradient(
        colors = listOf(FoggyGradientStart, FoggyGradientMiddle, FoggyGradientEnd)
    )

    val foggyGradientDark = Brush.verticalGradient(
        colors = listOf(FoggyGradientStartDark, FoggyGradientMiddleDark, FoggyGradientEndDark)
    )

    val nightGradient = Brush.verticalGradient(
        colors = listOf(NightGradientStart, NightGradientMiddle, NightGradientEnd)
    )
}

// Temperature color based on value
fun getTemperatureColor(temp: Double): Color {
    return when {
        temp < 0 -> TempCold
        temp < 10 -> TempCool
        temp < 20 -> TempMild
        temp < 30 -> TempWarm
        else -> TempHot
    }
}

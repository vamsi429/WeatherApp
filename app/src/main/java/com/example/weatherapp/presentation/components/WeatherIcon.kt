package com.example.weatherapp.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight static weather icon for use in forecast lists.
 * Unlike WeatherAnimation, this does NOT use infinite transitions,
 * making it safe to render in LazyColumn without performance cost.
 */
@Composable
fun WeatherIcon(weatherCode: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        when (weatherCode) {
            0 -> drawSunIcon()
            in 1..2 -> drawPartlyCloudyIcon()
            3 -> drawCloudIcon()
            in 45..48 -> drawFogIcon()
            in 51..57 -> drawDrizzleIcon()
            in 61..67 -> drawRainIcon()
            in 71..77 -> drawSnowIcon()
            in 80..82 -> drawRainIcon()
            in 85..86 -> drawSnowIcon()
            in 95..99 -> drawThunderIcon()
            else -> drawSunIcon()
        }
    }
}

private fun DrawScope.drawSunIcon() {
    val cx = size.width / 2
    val cy = size.height / 2
    val r = size.minDimension / 4.5f

    // Glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD700).copy(alpha = 0.35f), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 2.2f
        ),
        radius = r * 2.2f,
        center = Offset(cx, cy)
    )

    // Rays
    for (i in 0 until 8) {
        val angle = i * 45f * (PI / 180f).toFloat()
        val startDist = r * 1.2f
        val endDist = r * 1.7f
        drawLine(
            color = Color(0xFFFFB300),
            start = Offset(cx + startDist * cos(angle), cy + startDist * sin(angle)),
            end = Offset(cx + endDist * cos(angle), cy + endDist * sin(angle)),
            strokeWidth = r * 0.1f,
            cap = StrokeCap.Round
        )
    }

    // Sun body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE066), Color(0xFFFFD700), Color(0xFFFFA500)),
            center = Offset(cx - r * 0.15f, cy - r * 0.15f),
            radius = r * 1.3f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawPartlyCloudyIcon() {
    val cx = size.width / 2
    val cy = size.height / 2
    val r = size.minDimension / 7f

    // Sun behind
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD700).copy(alpha = 0.3f), Color.Transparent),
            center = Offset(cx + r * 1.5f, cy - r * 1.2f),
            radius = r * 2f
        ),
        radius = r * 2f,
        center = Offset(cx + r * 1.5f, cy - r * 1.2f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE066), Color(0xFFFFD700)),
            center = Offset(cx + r * 1.5f, cy - r * 1.2f)
        ),
        radius = r * 1.1f,
        center = Offset(cx + r * 1.5f, cy - r * 1.2f)
    )

    // Cloud in front
    drawStaticCloud(cx - r * 0.3f, cy + r * 0.3f, size.width * 0.42f, Color(0xFFE8EEF2))
}

private fun DrawScope.drawCloudIcon() {
    val cx = size.width / 2
    val cy = size.height / 2

    drawStaticCloud(cx + size.width * 0.05f, cy - size.height * 0.05f, size.width * 0.32f, Color(0xFF9EAAB5))
    drawStaticCloud(cx - size.width * 0.05f, cy + size.height * 0.05f, size.width * 0.4f, Color(0xFFB8C5D0))
}

private fun DrawScope.drawFogIcon() {
    val cx = size.width / 2
    listOf(0.3f, 0.45f, 0.6f, 0.75f).forEach { yFrac ->
        val alpha = if (yFrac == 0.45f || yFrac == 0.6f) 0.4f else 0.25f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFB0BEC5).copy(alpha = alpha),
                    Color(0xFFB0BEC5).copy(alpha = alpha),
                    Color.Transparent
                )
            ),
            topLeft = Offset(size.width * 0.05f, size.height * yFrac),
            size = Size(size.width * 0.9f, size.height * 0.1f),
            cornerRadius = CornerRadius(12f, 12f)
        )
    }
}

private fun DrawScope.drawDrizzleIcon() {
    drawStaticCloud(size.width * 0.5f, size.height * 0.22f, size.width * 0.32f, Color(0xFF9CA8B3))

    // Light rain drops
    val drops = listOf(0.3f, 0.5f, 0.7f)
    drops.forEach { xFrac ->
        drawLine(
            color = Color(0xFF87CEEB).copy(alpha = 0.6f),
            start = Offset(size.width * xFrac, size.height * 0.55f),
            end = Offset(size.width * xFrac, size.height * 0.65f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRainIcon() {
    drawStaticCloud(size.width * 0.5f, size.height * 0.2f, size.width * 0.38f, Color(0xFF6B7B8C))

    // Rain lines
    val drops = listOf(0.25f to 0.5f, 0.4f to 0.55f, 0.55f to 0.5f, 0.7f to 0.55f)
    drops.forEach { (xFrac, startY) ->
        drawLine(
            color = Color(0xFF6BA3D6).copy(alpha = 0.7f),
            start = Offset(size.width * xFrac, size.height * startY),
            end = Offset(size.width * xFrac - 2f, size.height * (startY + 0.18f)),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnowIcon() {
    drawStaticCloud(size.width * 0.5f, size.height * 0.2f, size.width * 0.35f, Color(0xFF8899AA))

    // Snowflakes as dots
    val flakes = listOf(
        0.3f to 0.55f, 0.5f to 0.6f, 0.7f to 0.55f,
        0.4f to 0.75f, 0.6f to 0.72f
    )
    flakes.forEach { (xFrac, yFrac) ->
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = size.minDimension * 0.035f,
            center = Offset(size.width * xFrac, size.height * yFrac)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.3f),
            radius = size.minDimension * 0.055f,
            center = Offset(size.width * xFrac, size.height * yFrac)
        )
    }
}

private fun DrawScope.drawThunderIcon() {
    drawStaticCloud(size.width * 0.5f, size.height * 0.18f, size.width * 0.4f, Color(0xFF3D4852))

    // Lightning bolt
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.32f)
        lineTo(size.width * 0.43f, size.height * 0.5f)
        lineTo(size.width * 0.52f, size.height * 0.5f)
        lineTo(size.width * 0.45f, size.height * 0.72f)
        lineTo(size.width * 0.57f, size.height * 0.45f)
        lineTo(size.width * 0.48f, size.height * 0.45f)
        lineTo(size.width * 0.54f, size.height * 0.32f)
        close()
    }
    drawPath(path = path, color = Color(0xFFFFEB3B).copy(alpha = 0.9f))
}

private fun DrawScope.drawStaticCloud(
    centerX: Float,
    centerY: Float,
    cloudWidth: Float,
    color: Color
) {
    val r = cloudWidth * 0.25f
    drawCircle(color = color, radius = r, center = Offset(centerX, centerY))
    drawCircle(color = color, radius = r * 0.8f, center = Offset(centerX - r * 0.9f, centerY + r * 0.2f))
    drawCircle(color = color, radius = r * 0.75f, center = Offset(centerX + r * 0.9f, centerY + r * 0.15f))
    drawCircle(color = color, radius = r * 0.65f, center = Offset(centerX - r * 0.5f, centerY - r * 0.4f))
    drawCircle(color = color, radius = r * 0.6f, center = Offset(centerX + r * 0.4f, centerY - r * 0.35f))
}

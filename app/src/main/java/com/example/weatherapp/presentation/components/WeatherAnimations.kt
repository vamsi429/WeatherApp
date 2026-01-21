package com.example.weatherapp.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Optimized Sunny Animation with glow effect
@Composable
fun Sunny(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "sunny")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunny_scale"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sunny_rotation"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunny_glow"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val sunRadius = size.minDimension / 4.5f * scale

        // Glow effect
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD700).copy(alpha = glowAlpha),
                    Color(0xFFFFD700).copy(alpha = 0.1f),
                    Color.Transparent
                ),
                center = Offset(centerX, centerY),
                radius = sunRadius * 2.5f
            ),
            radius = sunRadius * 2.5f,
            center = Offset(centerX, centerY)
        )

        // Rotating rays
        rotate(rotation, pivot = Offset(centerX, centerY)) {
            for (i in 0 until 12) {
                val angle = i * 30f
                val radians = angle * (PI / 180f).toFloat()
                val rayLength = sunRadius * 0.6f
                val startX = centerX + sunRadius * 1.1f * cos(radians)
                val startY = centerY + sunRadius * 1.1f * sin(radians)
                val endX = centerX + (sunRadius * 1.1f + rayLength) * cos(radians)
                val endY = centerY + (sunRadius * 1.1f + rayLength) * sin(radians)

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
                    ),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = sunRadius * 0.08f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Sun body with gradient
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE066), Color(0xFFFFD700), Color(0xFFFFA500)),
                center = Offset(centerX - sunRadius * 0.2f, centerY - sunRadius * 0.2f),
                radius = sunRadius * 1.5f
            ),
            radius = sunRadius,
            center = Offset(centerX, centerY)
        )
    }
}

// Optimized Rainy Animation - reduced particle count, better performance
@Composable
fun Rainy(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val canvasSizePx = with(density) { 200.dp.toPx() }

    // Reduced from 100 to 40 raindrops for better performance
    val raindrops = remember {
        List(40) {
            RaindropData(
                xOffset = Random.nextFloat() * canvasSizePx,
                startY = -Random.nextFloat() * canvasSizePx * 0.5f,
                duration = Random.nextInt(800, 1400),
                length = Random.nextFloat() * 15f + 15f,
                alpha = Random.nextFloat() * 0.4f + 0.4f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "rainy")

    // Single animation driving all raindrops with offset
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain_progress"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        // Draw cloud
        drawCloud(size.width * 0.5f, size.height * 0.15f, size.width * 0.4f, Color(0xFF6B7B8C))

        raindrops.forEach { drop ->
            val offsetProgress = (progress + drop.startY / canvasSizePx) % 1f
            val y = offsetProgress * (size.height * 1.3f) - size.height * 0.1f

            if (y > 0 && y < size.height) {
                drawLine(
                    color = Color(0xFF6BA3D6).copy(alpha = drop.alpha),
                    start = Offset(drop.xOffset, y),
                    end = Offset(drop.xOffset - 3f, y + drop.length),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

// Drizzle Animation - lighter rain effect
@Composable
fun Drizzle(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val canvasSizePx = with(density) { 200.dp.toPx() }

    val raindrops = remember {
        List(25) {
            RaindropData(
                xOffset = Random.nextFloat() * canvasSizePx,
                startY = -Random.nextFloat() * canvasSizePx * 0.5f,
                duration = Random.nextInt(1200, 2000),
                length = Random.nextFloat() * 8f + 6f,
                alpha = Random.nextFloat() * 0.3f + 0.2f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "drizzle")

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drizzle_progress"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        drawCloud(size.width * 0.5f, size.height * 0.18f, size.width * 0.35f, Color(0xFF9CA8B3))

        raindrops.forEach { drop ->
            val offsetProgress = (progress + drop.startY / canvasSizePx) % 1f
            val y = offsetProgress * (size.height * 1.2f)

            if (y > size.height * 0.25f && y < size.height) {
                drawLine(
                    color = Color(0xFF87CEEB).copy(alpha = drop.alpha),
                    start = Offset(drop.xOffset, y),
                    end = Offset(drop.xOffset, y + drop.length),
                    strokeWidth = 1.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

// Snow Animation
@Composable
fun Snowy(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val canvasSizePx = with(density) { 200.dp.toPx() }

    val snowflakes = remember {
        List(35) {
            SnowflakeData(
                x = Random.nextFloat() * canvasSizePx,
                startY = -Random.nextFloat() * canvasSizePx * 0.3f,
                size = Random.nextFloat() * 6f + 3f,
                swayAmplitude = Random.nextFloat() * 15f + 5f,
                speed = Random.nextFloat() * 0.3f + 0.7f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "snow")

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_progress"
    )

    val sway by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "snow_sway"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        // Draw cloud
        drawCloud(size.width * 0.5f, size.height * 0.12f, size.width * 0.38f, Color(0xFF8899AA))

        snowflakes.forEach { flake ->
            val offsetProgress = (progress * flake.speed + flake.startY / canvasSizePx) % 1f
            val y = offsetProgress * (size.height * 1.2f)
            val x = flake.x + sway * flake.swayAmplitude

            if (y > size.height * 0.2f && y < size.height) {
                // Draw snowflake as a small star
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = flake.size,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.4f),
                    radius = flake.size * 1.5f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

// Thunderstorm Animation
@Composable
fun Thunderstorm(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val canvasSizePx = with(density) { 200.dp.toPx() }

    val infiniteTransition = rememberInfiniteTransition(label = "thunder")

    val lightningAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                0f at 0
                0f at 1000
                1f at 1050
                0f at 1150
                0.7f at 1200
                0f at 1300
                0f at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "lightning"
    )

    val rainProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "thunder_rain"
    )

    val raindrops = remember {
        List(50) {
            RaindropData(
                xOffset = Random.nextFloat() * canvasSizePx,
                startY = -Random.nextFloat() * canvasSizePx * 0.3f,
                duration = 600,
                length = Random.nextFloat() * 20f + 15f,
                alpha = Random.nextFloat() * 0.5f + 0.4f
            )
        }
    }

    Canvas(modifier = modifier.size(200.dp)) {
        // Dark storm cloud
        drawCloud(size.width * 0.5f, size.height * 0.15f, size.width * 0.42f, Color(0xFF3D4852))

        // Lightning bolt
        if (lightningAlpha > 0.1f) {
            val lightningPath = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.25f)
                lineTo(size.width * 0.42f, size.height * 0.45f)
                lineTo(size.width * 0.52f, size.height * 0.45f)
                lineTo(size.width * 0.44f, size.height * 0.7f)
                lineTo(size.width * 0.58f, size.height * 0.4f)
                lineTo(size.width * 0.48f, size.height * 0.4f)
                lineTo(size.width * 0.55f, size.height * 0.25f)
                close()
            }
            drawPath(
                path = lightningPath,
                color = Color(0xFFFFEB3B).copy(alpha = lightningAlpha)
            )
            // Glow
            drawPath(
                path = lightningPath,
                color = Color.White.copy(alpha = lightningAlpha * 0.5f),
                style = Stroke(width = 8f)
            )
        }

        // Heavy rain
        raindrops.forEach { drop ->
            val offsetProgress = (rainProgress + drop.startY / canvasSizePx) % 1f
            val y = offsetProgress * (size.height * 1.3f)

            if (y > size.height * 0.25f && y < size.height) {
                drawLine(
                    color = Color(0xFF5C8DB8).copy(alpha = drop.alpha),
                    start = Offset(drop.xOffset, y),
                    end = Offset(drop.xOffset - 4f, y + drop.length),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

// Cloudy Animation
@Composable
fun Cloudy(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "cloudy")

    val cloud1Offset by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud1"
    )

    val cloud2Offset by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud2"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        // Back cloud
        drawCloud(
            centerX = size.width * 0.6f + cloud2Offset,
            centerY = size.height * 0.35f,
            cloudWidth = size.width * 0.35f,
            color = Color(0xFF9EAAB5)
        )

        // Front cloud
        drawCloud(
            centerX = size.width * 0.4f + cloud1Offset,
            centerY = size.height * 0.45f,
            cloudWidth = size.width * 0.45f,
            color = Color(0xFFB8C5D0)
        )
    }
}

// Partly Cloudy Animation (Sun with cloud)
@Composable
fun PartlyCloudy(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "partly_cloudy")

    val sunScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sun_scale"
    )

    val cloudOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloud_drift"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        val sunCenterX = size.width * 0.6f
        val sunCenterY = size.height * 0.3f
        val sunRadius = size.minDimension / 6f * sunScale

        // Sun glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD700).copy(alpha = 0.4f),
                    Color.Transparent
                ),
                center = Offset(sunCenterX, sunCenterY),
                radius = sunRadius * 2f
            ),
            radius = sunRadius * 2f,
            center = Offset(sunCenterX, sunCenterY)
        )

        // Sun
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE066), Color(0xFFFFD700)),
                center = Offset(sunCenterX, sunCenterY)
            ),
            radius = sunRadius,
            center = Offset(sunCenterX, sunCenterY)
        )

        // Cloud in front
        drawCloud(
            centerX = size.width * 0.4f + cloudOffset,
            centerY = size.height * 0.55f,
            cloudWidth = size.width * 0.5f,
            color = Color(0xFFE8EEF2)
        )
    }
}

// Foggy Animation
@Composable
fun Foggy(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "fog")

    val fog1Offset by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fog1"
    )

    val fog2Offset by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fog2"
    )

    val fog3Offset by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fog3"
    )

    Canvas(modifier = modifier.size(200.dp)) {
        // Multiple fog layers
        listOf(
            Triple(0.3f, fog1Offset, 0.25f),
            Triple(0.45f, fog2Offset, 0.35f),
            Triple(0.6f, fog3Offset, 0.3f),
            Triple(0.75f, fog1Offset * 0.5f, 0.2f)
        ).forEach { (yFraction, offset, alpha) ->
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFB0BEC5).copy(alpha = alpha),
                        Color(0xFFB0BEC5).copy(alpha = alpha),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(-size.width * 0.2f + offset, size.height * yFraction),
                size = Size(size.width * 1.4f, size.height * 0.12f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
            )
        }
    }
}

// Helper function to draw clouds
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(
    centerX: Float,
    centerY: Float,
    cloudWidth: Float,
    color: Color
) {
    val baseRadius = cloudWidth * 0.25f

    // Main cloud body - multiple overlapping circles
    drawCircle(color = color, radius = baseRadius, center = Offset(centerX, centerY))
    drawCircle(color = color, radius = baseRadius * 0.8f, center = Offset(centerX - baseRadius * 0.9f, centerY + baseRadius * 0.2f))
    drawCircle(color = color, radius = baseRadius * 0.75f, center = Offset(centerX + baseRadius * 0.9f, centerY + baseRadius * 0.15f))
    drawCircle(color = color, radius = baseRadius * 0.65f, center = Offset(centerX - baseRadius * 0.5f, centerY - baseRadius * 0.4f))
    drawCircle(color = color, radius = baseRadius * 0.6f, center = Offset(centerX + baseRadius * 0.4f, centerY - baseRadius * 0.35f))
}

// Data classes for particle effects
private data class RaindropData(
    val xOffset: Float,
    val startY: Float,
    val duration: Int,
    val length: Float,
    val alpha: Float
)

private data class SnowflakeData(
    val x: Float,
    val startY: Float,
    val size: Float,
    val swayAmplitude: Float,
    val speed: Float
)

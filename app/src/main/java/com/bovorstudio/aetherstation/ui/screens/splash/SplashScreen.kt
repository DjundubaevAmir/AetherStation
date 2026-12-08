package com.bovorstudio.aetherstation.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val logoAlpha = remember { Animatable(0f) }
    val bootProgress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_orbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "core_pulse"
    )

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 650))
        bootProgress.animateTo(1f, animationSpec = tween(durationMillis = 1450, easing = FastOutSlowInEasing))
        delay(200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF112240),
                        AetherColors.SpaceDeep
                    )
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
            .padding(horizontal = 32.dp, vertical = 48.dp)
    ) {
        // Subtle cosmic starfield background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Triple(0.12f, 0.14f, 2.5f),
                Triple(0.84f, 0.11f, 3.0f),
                Triple(0.24f, 0.30f, 1.8f),
                Triple(0.76f, 0.28f, 2.2f),
                Triple(0.08f, 0.56f, 2.0f),
                Triple(0.91f, 0.62f, 2.6f),
                Triple(0.18f, 0.82f, 2.4f),
                Triple(0.82f, 0.86f, 1.9f),
                Triple(0.50f, 0.08f, 2.0f),
                Triple(0.45f, 0.92f, 2.2f)
            )
            stars.forEach { (rx, ry, radius) ->
                drawCircle(
                    color = AetherColors.SkyAccent.copy(alpha = 0.45f),
                    radius = radius,
                    center = Offset(size.width * rx, size.height * ry)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(logoAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top studio badge
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "BOVOR STUDIO",
                    style = MaterialTheme.typography.titleSmall.copy(
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AetherColors.CyanAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ОРБИТАЛЬНОЕ ПОДРАЗДЕЛЕНИЕ РАЗРАБОТКИ",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = AetherColors.TextMuted
                )
            }

            // Center animated emblem + title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(modifier = Modifier.size(164.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension * 0.44f
                    val innerRadius = size.minDimension * 0.25f

                    // Outer dashed-like orbit rings
                    drawCircle(
                        color = AetherColors.CyanAccent.copy(alpha = 0.22f),
                        radius = outerRadius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = AetherColors.SkyAccent.copy(alpha = 0.16f),
                        radius = outerRadius * 0.76f,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    // Rotating orbital arc + satellite beacon
                    rotate(degrees = orbitAngle, pivot = center) {
                        drawArc(
                            color = AetherColors.CyanAccent,
                            startAngle = -35f,
                            sweepAngle = 115f,
                            useCenter = false,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        val satX = center.x + outerRadius * cos(-35.0 * PI / 180.0).toFloat()
                        val satY = center.y + outerRadius * sin(-35.0 * PI / 180.0).toFloat()
                        drawCircle(
                            color = AetherColors.AmberWarn,
                            radius = 6.dp.toPx(),
                            center = Offset(satX, satY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.5.dp.toPx(),
                            center = Offset(satX, satY)
                        )
                    }

                    // Hexagonal Bovor Studio / Station Core emblem
                    val hexPath = Path().apply {
                        for (i in 0 until 6) {
                            val angle = (-90.0 + i * 60.0) * PI / 180.0
                            val px = center.x + innerRadius * cos(angle).toFloat()
                            val py = center.y + innerRadius * sin(angle).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(
                        path = hexPath,
                        color = AetherColors.SpaceSurfaceElevated
                    )
                    drawPath(
                        path = hexPath,
                        color = AetherColors.CyanAccent,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Pulsing reactor center
                    drawCircle(
                        color = AetherColors.CyanAccent.copy(alpha = 0.28f),
                        radius = innerRadius * 0.56f * pulse,
                        center = center
                    )
                    drawCircle(
                        color = AetherColors.CyanAccent,
                        radius = innerRadius * 0.30f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = innerRadius * 0.13f,
                        center = center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "AETHERSTATION",
                    style = MaterialTheme.typography.displaySmall.copy(
                        letterSpacing = 3.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = AetherColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Стратегия управления орбитальной станцией",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AetherColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            // Bottom telemetry boot progress & authors
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { bootProgress.value },
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = AetherColors.CyanAccent,
                    trackColor = AetherColors.SpaceBorder
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "ИНИЦИАЛИЗАЦИЯ ОРБИТАЛЬНОЙ ТЕЛЕМЕТРИИ... ${(bootProgress.value * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Bovor Studio · Джундубаев Амир, Таубаев Бекзат",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

package com.bovorstudio.aetherstation.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bovorstudio.aetherstation.domain.model.ModuleCategory
import com.bovorstudio.aetherstation.domain.model.StationModule
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.model.StationTopology
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

fun categoryAccentColor(category: ModuleCategory): Color = when (category) {
    ModuleCategory.CORE -> AetherColors.CyanAccent
    ModuleCategory.POWER -> AetherColors.AmberWarn
    ModuleCategory.LIFE_SUPPORT -> AetherColors.EmeraldOk
    ModuleCategory.CREW -> AetherColors.SkyAccent
    ModuleCategory.INDUSTRY -> AetherColors.VioletTech
    ModuleCategory.DEFENSE -> Color(0xFF60A5FA)
}

@Composable
fun StationMapCanvas(
    station: StationState,
    selectedSlotIndex: Int?,
    onSlotTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "station_map")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "energy_pulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(station.modules, selectedSlotIndex) {
                detectTapGestures { tapOffset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxOrbitRadius = (minOf(size.width, size.height) * 0.43f)
                    val hitRadius = (minOf(size.width, size.height) * 0.095f).coerceAtLeast(36f)

                    var closestSlot: Int? = null
                    var bestDist = Float.MAX_VALUE

                    for (node in StationTopology.nodes) {
                        val pos = nodePosition(center, maxOrbitRadius, node)
                        val dist = hypot(tapOffset.x - pos.x, tapOffset.y - pos.y)
                        if (dist <= hitRadius && dist < bestDist) {
                            bestDist = dist
                            closestSlot = node.index
                        }
                    }

                    if (closestSlot != null) {
                        onSlotTapped(closestSlot)
                    }
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxOrbitRadius = minOf(size.width, size.height) * 0.43f

        // 1. Deep orbital space backdrop + scenario-specific planet horizon glow
        val horizonColor = Color(station.scenario.horizonColorHex)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    AetherColors.SpaceDeep,
                    Color(0xFF0A1426),
                    horizonColor.copy(alpha = 0.16f)
                )
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    horizonColor.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 1.18f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.5f, size.height * 1.18f)
        )

        // 2. Deterministic crisp starfield
        drawStarfield()

        // 3. Tactical radar rings
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        drawCircle(
            color = AetherColors.SpaceBorder.copy(alpha = 0.55f),
            radius = maxOrbitRadius * 0.44f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx(), pathEffect = dashEffect)
        )
        drawCircle(
            color = AetherColors.SpaceBorder.copy(alpha = 0.35f),
            radius = maxOrbitRadius * 0.82f,
            center = center,
            style = Stroke(width = 1.2.dp.toPx(), pathEffect = dashEffect)
        )

        // Compute positions map once
        val positions = StationTopology.nodes.associate { node ->
            node.index to nodePosition(center, maxOrbitRadius, node)
        }

        // 4. Draw docking conduits & animated power pulses
        for ((fromIdx, toIdx) in StationTopology.edges) {
            val fromPos = positions[fromIdx] ?: continue
            val toPos = positions[toIdx] ?: continue
            val fromMod = station.moduleAt(fromIdx)
            val toMod = station.moduleAt(toIdx)

            val bothBuilt = fromMod != null && toMod != null
            val bothPowered = bothBuilt && fromMod.isPowered && toMod.isPowered
            val oneBuilt = fromMod != null || toMod != null

            val lineColor = when {
                bothPowered -> AetherColors.CyanAccent.copy(alpha = 0.65f)
                bothBuilt -> AetherColors.TextMuted.copy(alpha = 0.45f)
                oneBuilt -> AetherColors.SpaceBorder.copy(alpha = 0.55f)
                else -> AetherColors.SpaceBorder.copy(alpha = 0.22f)
            }
            val lineWidth = if (bothBuilt) 3.dp.toPx() else 1.2.dp.toPx()

            drawLine(
                color = lineColor,
                start = fromPos,
                end = toPos,
                strokeWidth = lineWidth,
                cap = StrokeCap.Round
            )

            // Animated traveling energy pulse along active power conduits
            if (bothPowered) {
                val px = fromPos.x + (toPos.x - fromPos.x) * pulsePhase
                val py = fromPos.y + (toPos.y - fromPos.y) * pulsePhase
                drawCircle(
                    color = AetherColors.CyanAccent,
                    radius = 3.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // 5. Draw all 13 orbital slot nodes
        val coreRadius = (minOf(size.width, size.height) * 0.088f).coerceIn(26.dp.toPx(), 38.dp.toPx())
        val moduleRadius = (minOf(size.width, size.height) * 0.072f).coerceIn(21.dp.toPx(), 31.dp.toPx())
        val emptyRadius = moduleRadius * 0.78f

        for (node in StationTopology.nodes) {
            val pos = positions[node.index] ?: continue
            val module = station.moduleAt(node.index)
            val isSelected = selectedSlotIndex == node.index
            val isUnlocked = station.isSlotUnlocked(node.index)

            if (module != null) {
                val radius = if (module.isCore) coreRadius else moduleRadius
                drawBuiltModuleNode(
                    center = pos,
                    radius = radius,
                    module = module,
                    isSelected = isSelected,
                    textMeasurer = textMeasurer
                )
            } else {
                drawEmptySlotNode(
                    center = pos,
                    radius = emptyRadius,
                    isUnlocked = isUnlocked,
                    isSelected = isSelected,
                    textMeasurer = textMeasurer
                )
            }
        }
    }
}

private fun nodePosition(
    center: Offset,
    maxOrbitRadius: Float,
    node: StationTopology.SlotNode
): Offset {
    if (node.ring == 0) return center
    val rad = node.angleDegrees * PI / 180.0
    val r = maxOrbitRadius * node.normalizedRadius
    return Offset(
        x = center.x + (r * cos(rad)).toFloat(),
        y = center.y + (r * sin(rad)).toFloat()
    )
}

private fun DrawScope.drawStarfield() {
    val stars = listOf(
        Triple(0.08f, 0.12f, 1.8f), Triple(0.19f, 0.07f, 1.4f),
        Triple(0.35f, 0.11f, 2.0f), Triple(0.62f, 0.06f, 1.5f),
        Triple(0.81f, 0.10f, 2.2f), Triple(0.92f, 0.19f, 1.6f),
        Triple(0.06f, 0.42f, 1.5f), Triple(0.94f, 0.45f, 2.0f),
        Triple(0.11f, 0.74f, 1.7f), Triple(0.89f, 0.72f, 1.5f),
        Triple(0.24f, 0.89f, 1.9f), Triple(0.75f, 0.91f, 1.6f),
        Triple(0.49f, 0.04f, 1.4f), Triple(0.14f, 0.27f, 1.2f),
        Triple(0.86f, 0.31f, 1.3f)
    )
    stars.forEach { (rx, ry, r) ->
        drawCircle(
            color = Color.White.copy(alpha = 0.42f),
            radius = r,
            center = Offset(size.width * rx, size.height * ry)
        )
    }
}

private fun DrawScope.drawBuiltModuleNode(
    center: Offset,
    radius: Float,
    module: StationModule,
    isSelected: Boolean,
    textMeasurer: TextMeasurer
) {
    val accent = if (module.isPowered) {
        categoryAccentColor(module.type.category)
    } else {
        AetherColors.TextMuted
    }

    // Selection halo
    if (isSelected) {
        drawCircle(
            color = accent.copy(alpha = 0.28f),
            radius = radius + 8.dp.toPx(),
            center = center
        )
    }

    // Outer ambient glow
    drawCircle(
        color = accent.copy(alpha = 0.14f),
        radius = radius + 4.dp.toPx(),
        center = center
    )

    // Hexagonal chassis for core, sleek octagon/circle for modules
    if (module.isCore) {
        val hex = Path().apply {
            for (i in 0 until 6) {
                val angle = (-90.0 + i * 60.0) * PI / 180.0
                val px = center.x + radius * cos(angle).toFloat()
                val py = center.y + radius * sin(angle).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(path = hex, color = AetherColors.SpaceSurfaceElevated)
        drawPath(path = hex, color = accent, style = Stroke(width = 2.6.dp.toPx()))
    } else {
        drawCircle(
            color = AetherColors.SpaceSurfaceElevated,
            radius = radius,
            center = center
        )
        drawCircle(
            color = AetherColors.SpaceBorder,
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        // Health integrity arc around node border
        val hpColor = when {
            !module.isPowered -> AetherColors.TextMuted
            module.healthPercent < 50f -> AetherColors.CrimsonAlert
            module.healthPercent < 80f -> AetherColors.AmberWarn
            else -> accent
        }
        val sweep = 360f * (module.healthPercent / 100f).coerceIn(0f, 1f)
        drawArc(
            color = hpColor,
            startAngle = -90f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Short code text inside node
    val codeLayout = textMeasurer.measure(
        text = module.type.shortCode,
        style = TextStyle(
            color = if (module.isPowered) AetherColors.TextPrimary else AetherColors.TextMuted,
            fontSize = if (module.isCore) 12.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    )
    drawText(
        textLayoutResult = codeLayout,
        topLeft = Offset(
            x = center.x - codeLayout.size.width / 2f,
            y = center.y - codeLayout.size.height / 2f - if (module.isCore) 0f else 4.dp.toPx()
        )
    )

    // Level indicator / OFF tag under short code
    if (!module.isCore) {
        val subText = if (!module.isPowered) "OFF" else "L${module.level}"
        val subColor = if (!module.isPowered) AetherColors.CrimsonAlert else accent
        val subLayout = textMeasurer.measure(
            text = subText,
            style = TextStyle(
                color = subColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        )
        drawText(
            textLayoutResult = subLayout,
            topLeft = Offset(
                x = center.x - subLayout.size.width / 2f,
                y = center.y + 4.dp.toPx()
            )
        )
    }
}

private fun DrawScope.drawEmptySlotNode(
    center: Offset,
    radius: Float,
    isUnlocked: Boolean,
    isSelected: Boolean,
    textMeasurer: TextMeasurer
) {
    if (isUnlocked) {
        if (isSelected) {
            drawCircle(
                color = AetherColors.CyanAccent.copy(alpha = 0.25f),
                radius = radius + 6.dp.toPx(),
                center = center
            )
        }
        drawCircle(
            color = AetherColors.SpaceSurface.copy(alpha = 0.85f),
            radius = radius,
            center = center
        )
        drawCircle(
            color = AetherColors.CyanAccent.copy(alpha = 0.65f),
            radius = radius,
            center = center,
            style = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
        )
        val plusLayout = textMeasurer.measure(
            text = "+",
            style = TextStyle(
                color = AetherColors.CyanAccent,
                fontSize = 18.sp,
                fontWeight = FontWeight.Light
            )
        )
        drawText(
            textLayoutResult = plusLayout,
            topLeft = Offset(
                x = center.x - plusLayout.size.width / 2f,
                y = center.y - plusLayout.size.height / 2f - 1.dp.toPx()
            )
        )
    } else {
        drawCircle(
            color = AetherColors.SpaceSurface.copy(alpha = 0.45f),
            radius = radius * 0.62f,
            center = center
        )
        drawCircle(
            color = AetherColors.SpaceBorder.copy(alpha = 0.55f),
            radius = radius * 0.62f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

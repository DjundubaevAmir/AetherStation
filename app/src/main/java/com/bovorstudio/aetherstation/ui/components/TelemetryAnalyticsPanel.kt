package com.bovorstudio.aetherstation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bovorstudio.aetherstation.domain.engine.TechCatalog
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.model.TelemetryPoint
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlin.math.roundToInt

private data class ChartSeries(
    val label: String,
    val color: Color,
    val selector: (TelemetryPoint) -> Float
)

@Composable
fun TelemetryAnalyticsPanel(
    station: StationState,
    modifier: Modifier = Modifier
) {
    var selectedChartGroup by remember { mutableIntStateOf(0) }

    val seriesList = remember(selectedChartGroup) {
        when (selectedChartGroup) {
            0 -> listOf(
                ChartSeries("O₂", AetherColors.CyanAccent) { it.oxygen },
                ChartSeries("H₂O", AetherColors.SkyAccent) { it.water },
                ChartSeries("Еда", AetherColors.EmeraldOk) { it.food }
            )
            1 -> listOf(
                ChartSeries("Сплав", AetherColors.AmberWarn) { it.alloy },
                ChartSeries("Наука", AetherColors.VioletTech) { it.science }
            )
            else -> listOf(
                ChartSeries("Мораль %", AetherColors.EmeraldOk) { it.morale },
                ChartSeries("Корпус %", AetherColors.CrimsonAlert) { it.hull }
            )
        }
    }

    val moraleKpd = when {
        station.morale >= 80f -> "115% (высокий подъём)"
        station.morale < 30f -> "75% (усталость)"
        else -> "100% (норма)"
    }
    val avgModuleHp = if (station.modules.isNotEmpty()) {
        station.modules.map { it.healthPercent }.average().roundToInt()
    } else {
        100
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AetherColors.SpaceDeep)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Telemetry chart card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AetherColors.SpaceSurface)
                .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ТЕЛЕМЕТРИЯ ЗА ПОСЛЕДНИЕ ${station.telemetry.size} СОЛ.",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AetherColors.TextPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Биосфера", "Ресурсы", "Станция %").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedChartGroup == idx,
                        onClick = { selectedChartGroup = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AetherColors.CyanAccent.copy(alpha = 0.2f),
                            selectedLabelColor = AetherColors.CyanAccent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Canvas multi-line chart
            TelemetryLineChartCanvas(
                points = station.telemetry,
                series = seriesList,
                fixedMax = if (selectedChartGroup == 2) 100f else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                seriesList.forEach { s ->
                    val latest = station.telemetry.lastOrNull()?.let(s.selector)?.roundToInt() ?: 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(s.color)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${s.label}: $latest",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Station & Crew diagnostics card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AetherColors.SpaceSurface)
                .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "СВОДКА ЭКИПАЖА И ЭНЕРГОСЕТИ",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = AetherColors.CyanAccent
            )
            DiagRow("Экипаж / Вместимость", "${station.crewCount} / ${station.crewCapacity} чел. (цель ${station.scenario.targetCrew})")
            DiagRow("КПД от морали", moraleKpd)
            DiagRow(
                "Энергосеть (ген. / потр.)",
                "+${station.deltas.energyGenerated.roundToInt()} ⚡ / -${station.deltas.energyConsumed.roundToInt()} ⚡"
            )
            DiagRow("Отсеки / Ср. прочность", "${station.modules.size}/13 · $avgModuleHp%")
            DiagRow("Разрешено кризисов", "${station.crisesResolved}")
        }

        // Active tech bonuses card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AetherColors.SpaceSurface)
                .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "АКТИВНЫЕ ТЕХНОЛОГИИ (${station.researchedTechIds.size}/12)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = AetherColors.VioletTech
            )
            if (station.researchedTechIds.isEmpty()) {
                Text(
                    text = "Пока нет изученных технологий — накопите очки науки 🔬 во вкладке «Технологии».",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextMuted
                )
            } else {
                station.researchedTechIds.mapNotNull { TechCatalog.byId(it) }.forEach { tech ->
                    Text(
                        text = "• ${tech.title}: ${tech.effectSummary}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = AetherColors.TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = AetherColors.TextPrimary
        )
    }
}

@Composable
private fun TelemetryLineChartCanvas(
    points: List<TelemetryPoint>,
    series: List<ChartSeries>,
    fixedMax: Float?,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AetherColors.SpaceDeep)
            .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Horizontal dashed grid lines
        val gridDash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        for (i in 0..3) {
            val y = h * (i / 3f)
            drawLine(
                color = AetherColors.SpaceBorder.copy(alpha = 0.6f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = gridDash
            )
        }

        if (points.isEmpty()) return@Canvas

        val maxVal = fixedMax ?: run {
            val computed = series.flatMap { s -> points.map(s.selector) }.maxOrNull() ?: 100f
            computed.coerceAtLeast(50f) * 1.1f
        }

        series.forEach { s ->
            if (points.size == 1) {
                val v = s.selector(points.first()).coerceIn(0f, maxVal)
                val y = h - (v / maxVal) * h
                drawCircle(color = s.color, radius = 4.dp.toPx(), center = Offset(w * 0.5f, y))
            } else {
                val path = Path()
                val stepX = w / (points.size - 1).coerceAtLeast(1)
                points.forEachIndexed { idx, pt ->
                    val x = idx * stepX
                    val v = s.selector(pt).coerceIn(0f, maxVal)
                    val y = h - (v / maxVal) * h
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = s.color,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
                // Highlight latest point
                val lastV = s.selector(points.last()).coerceIn(0f, maxVal)
                val lastY = h - (lastV / maxVal) * h
                drawCircle(color = s.color, radius = 4.dp.toPx(), center = Offset(w, lastY))
            }
        }
    }
}

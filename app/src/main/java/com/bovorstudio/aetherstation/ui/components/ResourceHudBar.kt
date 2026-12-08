package com.bovorstudio.aetherstation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlin.math.roundToInt

@Composable
fun ResourceHudBar(
    station: StationState,
    slotNumber: Int,
    onBackClick: () -> Unit,
    onRestartClick: () -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deltas = station.deltas
    val scenarioAccent = Color(station.scenario.horizonColorHex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AetherColors.SpaceSurface.copy(alpha = 0.96f))
            .border(width = 1.dp, color = AetherColors.SpaceBorder)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "В центр управления",
                    tint = AetherColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = station.stationName.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = AetherColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusBadge(
                        text = "СЛОТ #$slotNumber",
                        accent = scenarioAccent
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    StatusBadge(
                        text = "СОЛ ${station.currentSol}/${station.scenario.targetSols}",
                        accent = AetherColors.CyanAccent
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${station.scenario.orbitLabel} · 👥 ${station.crewCount}/${station.crewCapacity} (цель ${station.scenario.targetCrew}) · 🛡️ ${station.hullIntegrity.roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onRestartClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Перезапустить сценарий",
                        tint = AetherColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onAboutClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "О приложении",
                        tint = AetherColors.CyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HudResourceChip(
                icon = "⚡",
                value = "${station.energyStorage.roundToInt()}",
                delta = deltas.energyNet,
                accent = if (deltas.energyNet >= 0f) AetherColors.AmberWarn else AetherColors.CrimsonAlert,
                modifier = Modifier.weight(1f)
            )
            HudResourceChip(
                icon = "💨",
                value = "${station.oxygen.roundToInt()}",
                delta = deltas.oxygenDelta,
                accent = if (station.oxygen > 25f) AetherColors.CyanAccent else AetherColors.CrimsonAlert,
                modifier = Modifier.weight(1f)
            )
            HudResourceChip(
                icon = "💧",
                value = "${station.water.roundToInt()}",
                delta = deltas.waterDelta,
                accent = if (station.water > 25f) AetherColors.SkyAccent else AetherColors.CrimsonAlert,
                modifier = Modifier.weight(1f)
            )
            HudResourceChip(
                icon = "🌱",
                value = "${station.food.roundToInt()}",
                delta = deltas.foodDelta,
                accent = if (station.food > 25f) AetherColors.EmeraldOk else AetherColors.CrimsonAlert,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HudResourceChip(
                icon = "🧠",
                value = "${station.morale.roundToInt()}%",
                delta = deltas.moraleDelta,
                accent = when {
                    station.morale >= 70f -> AetherColors.EmeraldOk
                    station.morale >= 35f -> AetherColors.AmberWarn
                    else -> AetherColors.CrimsonAlert
                },
                modifier = Modifier.weight(1f)
            )
            HudResourceChip(
                icon = "🔩",
                value = "${station.alloy.roundToInt()}",
                delta = deltas.alloyDelta,
                accent = AetherColors.AmberWarn,
                modifier = Modifier.weight(1f)
            )
            HudResourceChip(
                icon = "🔬",
                value = "${station.science.roundToInt()}",
                delta = deltas.scienceDelta,
                accent = AetherColors.VioletTech,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatusBadge(text: String, accent: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = accent,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    )
}

@Composable
private fun HudResourceChip(
    icon: String,
    value: String,
    delta: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val roundedDelta = delta.roundToInt()
    val deltaText = when {
        roundedDelta > 0 -> "+$roundedDelta"
        roundedDelta < 0 -> "$roundedDelta"
        else -> "0"
    }
    val deltaColor = when {
        roundedDelta > 0 -> AetherColors.EmeraldOk
        roundedDelta < 0 -> AetherColors.CrimsonAlert
        else -> AetherColors.TextMuted
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AetherColors.SpaceSurfaceElevated)
            .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                maxLines = 1
            )
        }
        Text(
            text = deltaText,
            style = MaterialTheme.typography.labelSmall,
            color = deltaColor,
            maxLines = 1
        )
    }
}

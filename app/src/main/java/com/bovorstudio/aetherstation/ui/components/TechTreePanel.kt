package com.bovorstudio.aetherstation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bovorstudio.aetherstation.domain.engine.TechCatalog
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.model.TechBranch
import com.bovorstudio.aetherstation.domain.model.Technology
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlin.math.roundToInt

@Composable
fun TechTreePanel(
    station: StationState,
    onResearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedBranch by remember { mutableStateOf(TechBranch.ENERGY_DEFENSE) }
    val branchTechs = remember(selectedBranch) { TechCatalog.byBranch(selectedBranch) }
    val branchColor = Color(selectedBranch.accentHex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AetherColors.SpaceDeep)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Summary bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AetherColors.SpaceSurface)
                .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ДЕРЕВО ТЕХНОЛОГИЙ",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "Открыто ${station.researchedTechIds.size}/12 · Цель орбиты: ≥ ${station.scenario.targetTechs}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherColors.TextSecondary
                )
            }
            Text(
                text = "🔬 ${station.science.roundToInt()}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AetherColors.VioletTech
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Branch selector chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TechBranch.entries.forEach { branch ->
                val accent = Color(branch.accentHex)
                val shortName = when (branch) {
                    TechBranch.ENERGY_DEFENSE -> "Энергия"
                    TechBranch.BIOSPHERE_CREW -> "Биосфера"
                    TechBranch.ORBITAL_ENGINEERING -> "Инженерия"
                }
                val unlockedInBranch = TechCatalog.byBranch(branch).count { it.id in station.researchedTechIds }
                FilterChip(
                    selected = selectedBranch == branch,
                    onClick = { selectedBranch = branch },
                    label = {
                        Text(
                            text = "$shortName ($unlockedInBranch/4)",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.22f),
                        selectedLabelColor = accent
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tier 1 -> Tier 4 vertical chain
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            branchTechs.forEachIndexed { index, tech ->
                val isResearched = tech.id in station.researchedTechIds
                val prereqMet = tech.prerequisiteId == null || tech.prerequisiteId in station.researchedTechIds
                val canAfford = station.science >= tech.scienceCost

                TechNodeCard(
                    tech = tech,
                    branchColor = branchColor,
                    isResearched = isResearched,
                    prereqMet = prereqMet,
                    canAfford = canAfford,
                    onResearch = { onResearch(tech.id) }
                )

                if (index < branchTechs.lastIndex) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = if (isResearched) AetherColors.EmeraldOk else AetherColors.SpaceBorder,
                        modifier = Modifier
                            .padding(vertical = 3.dp)
                            .size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TechNodeCard(
    tech: Technology,
    branchColor: Color,
    isResearched: Boolean,
    prereqMet: Boolean,
    canAfford: Boolean,
    onResearch: () -> Unit
) {
    val borderColor = when {
        isResearched -> AetherColors.EmeraldOk
        prereqMet && canAfford -> branchColor
        prereqMet -> branchColor.copy(alpha = 0.4f)
        else -> AetherColors.SpaceBorder
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isResearched) AetherColors.EmeraldOk.copy(alpha = 0.09f) else AetherColors.SpaceSurface
            )
            .border(if (isResearched || (prereqMet && canAfford)) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "УРОВЕНЬ ${tech.tier} · ${tech.branch.title.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isResearched) AetherColors.EmeraldOk else branchColor
                )
                Text(
                    text = tech.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (prereqMet || isResearched) AetherColors.TextPrimary else AetherColors.TextMuted
                )
            }

            if (isResearched) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AetherColors.EmeraldOk.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = AetherColors.EmeraldOk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Изучено",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AetherColors.EmeraldOk
                    )
                }
            } else if (!prereqMet) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AetherColors.SpaceSurfaceElevated)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Заблокировано",
                        tint = AetherColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Button(
                    onClick = onResearch,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = branchColor,
                        contentColor = AetherColors.SpaceDeep
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${tech.scienceCost} 🔬",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Text(
            text = tech.description,
            style = MaterialTheme.typography.bodySmall,
            color = AetherColors.TextSecondary
        )

        Text(
            text = "Эффект: ${tech.effectSummary}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isResearched) AetherColors.EmeraldOk else branchColor
        )
    }
}

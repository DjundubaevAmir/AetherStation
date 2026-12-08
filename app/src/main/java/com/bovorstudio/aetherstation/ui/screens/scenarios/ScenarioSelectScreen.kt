package com.bovorstudio.aetherstation.ui.screens.scenarios

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bovorstudio.aetherstation.domain.engine.SimulationEngine
import com.bovorstudio.aetherstation.domain.model.Scenario
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun ScenarioSelectScreen(
    preselectedSlot: Int?,
    authRepository: AuthRepository,
    gameRepository: GameRepository,
    simulationEngine: SimulationEngine,
    onBack: () -> Unit,
    onLaunchSlot: (Int) -> Unit
) {
    val commander by authRepository.observeActiveCommander().collectAsStateWithLifecycle(initialValue = null)
    val existingSlots by remember(commander?.id) {
        commander?.id?.let { gameRepository.observeSaveSlots(it) } ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedScenario by remember { mutableStateOf(ScenarioCatalog.EARTH_HORIZON) }
    var stationName by remember { mutableStateOf(ScenarioCatalog.EARTH_HORIZON.title) }
    var targetSlot by remember {
        mutableIntStateOf(preselectedSlot?.coerceIn(1, 3) ?: 1)
    }
    var isLaunching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Auto-pick first free slot if no slot was explicitly preselected
    var autoPickedSlot by remember { mutableStateOf(preselectedSlot != null) }
    if (!autoPickedSlot && existingSlots.isNotEmpty()) {
        val occupied = existingSlots.map { it.slotNumber }.toSet()
        targetSlot = (1..3).firstOrNull { it !in occupied } ?: 1
        autoPickedSlot = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherColors.SpaceDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Назад",
                    tint = AetherColors.TextPrimary
                )
            }
            Column {
                Text(
                    text = "Выбор орбиты экспедиции",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "4 уникальные кампании с разными условиями среды",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScenarioCatalog.all.forEach { scenario ->
                ScenarioCard(
                    scenario = scenario,
                    selected = scenario.id == selectedScenario.id,
                    onClick = {
                        selectedScenario = scenario
                        stationName = scenario.title
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Station name & slot choice
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AetherColors.SpaceSurface)
                    .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = stationName,
                    onValueChange = { stationName = it },
                    label = { Text("Название станции") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AetherColors.CyanAccent,
                        unfocusedBorderColor = AetherColors.SpaceBorder,
                        focusedLabelColor = AetherColors.CyanAccent,
                        unfocusedLabelColor = AetherColors.TextSecondary,
                        focusedTextColor = AetherColors.TextPrimary,
                        unfocusedTextColor = AetherColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Слот сохранения в Room БД:",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherColors.TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..3).forEach { slotNum ->
                        val occupied = existingSlots.find { it.slotNumber == slotNum }
                        FilterChip(
                            selected = targetSlot == slotNum,
                            onClick = { targetSlot = slotNum },
                            label = {
                                Text(
                                    text = if (occupied == null) "Слот #$slotNum" else "Слот #$slotNum*",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AetherColors.CyanAccent.copy(alpha = 0.22f),
                                selectedLabelColor = AetherColors.CyanAccent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val overwriteTarget = existingSlots.find { it.slotNumber == targetSlot }
                if (overwriteTarget != null) {
                    Text(
                        text = "* Слот #$targetSlot занят («${overwriteTarget.stationName}», сол ${overwriteTarget.currentSol}) — будет перезаписан.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherColors.AmberWarn
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Launch button dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AetherColors.SpaceSurface)
                .border(1.dp, AetherColors.SpaceBorder)
                .padding(14.dp)
        ) {
            Button(
                onClick = {
                    val cmdId = commander?.id ?: return@Button
                    if (isLaunching) return@Button
                    isLaunching = true
                    scope.launch {
                        val initialState = simulationEngine.createInitialState(
                            scenario = selectedScenario,
                            stationName = stationName.trim().ifBlank { selectedScenario.title }
                        )
                        gameRepository.saveSlot(cmdId, targetSlot, initialState)
                        isLaunching = false
                        onLaunchSlot(targetSlot)
                    }
                },
                enabled = !isLaunching && commander != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(selectedScenario.horizonColorHex),
                    contentColor = AetherColors.SpaceDeep
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ЗАПУСТИТЬ «${selectedScenario.title.uppercase()}» В СЛОТ #$targetSlot",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun ScenarioCard(
    scenario: Scenario,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(scenario.horizonColorHex)
    val stars = "★".repeat(scenario.difficultyStars) + "☆".repeat((4 - scenario.difficultyStars).coerceAtLeast(0))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.12f) else AetherColors.SpaceSurface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else AetherColors.SpaceBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = scenario.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = AetherColors.TextPrimary
                    )
                    Text(
                        text = scenario.orbitLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = accent
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stars,
                    style = MaterialTheme.typography.labelMedium,
                    color = AetherColors.AmberWarn
                )
                Text(
                    text = scenario.difficultyLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherColors.TextSecondary
                )
            }
        }

        Text(
            text = scenario.description,
            style = MaterialTheme.typography.bodySmall,
            color = AetherColors.TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "☀ ${(scenario.solarEfficiency * 100).toInt()}% · 🔩 ${(scenario.alloyOutputMultiplier * 100).toInt()}% · 💧 ${(scenario.waterOutputMultiplier * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = AetherColors.TextPrimary
            )
            Text(
                text = "Цель: ${scenario.targetSols} сол · 👥 ${scenario.targetCrew} · 🔬 ${scenario.targetTechs}",
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

package com.bovorstudio.aetherstation.ui.screens.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bovorstudio.aetherstation.domain.model.CrisisChoice
import com.bovorstudio.aetherstation.domain.model.CrisisEvent
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.LogEntry
import com.bovorstudio.aetherstation.domain.model.LogSeverity
import com.bovorstudio.aetherstation.domain.model.ModuleCategory
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.StationModule
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.ui.components.ResourceHudBar
import com.bovorstudio.aetherstation.ui.components.StationMapCanvas
import com.bovorstudio.aetherstation.ui.components.TechTreePanel
import com.bovorstudio.aetherstation.ui.components.TelemetryAnalyticsPanel
import com.bovorstudio.aetherstation.ui.components.categoryAccentColor
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBackToHome: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.onClearFeedback()
        }
    }

    Scaffold(
        containerColor = AetherColors.SpaceDeep,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AetherColors.CyanAccent)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Top Telemetry HUD
            ResourceHudBar(
                station = uiState.station,
                slotNumber = uiState.slotNumber,
                onBackClick = onBackToHome,
                onRestartClick = viewModel::onRestartScenario,
                onAboutClick = onOpenAbout
            )

            // 2. Compact 4-tab switcher (Map / Tech / Telemetry / Log)
            InGameTabStrip(
                selectedTab = uiState.selectedTab,
                techCount = uiState.station.researchedTechIds.size,
                onSelectTab = viewModel::onSelectTab
            )

            // 3. Active workspace view
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (uiState.selectedTab) {
                    GameTab.MAP -> {
                        StationMapCanvas(
                            station = uiState.station,
                            selectedSlotIndex = uiState.selectedSlotIndex,
                            onSlotTapped = viewModel::onSlotTapped
                        )
                        if (uiState.hintsEnabled) {
                            Text(
                                text = "Нажмите на «+» для постройки или на отсек для управления",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherColors.TextSecondary,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(AetherColors.SpaceDeep.copy(alpha = 0.72f))
                                    .border(1.dp, AetherColors.SpaceBorder.copy(alpha = 0.7f), RoundedCornerShape(99.dp))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    GameTab.TECH -> {
                        TechTreePanel(
                            station = uiState.station,
                            onResearch = viewModel::onResearchTechnology
                        )
                    }

                    GameTab.TELEMETRY -> {
                        TelemetryAnalyticsPanel(station = uiState.station)
                    }

                    GameTab.LOG -> {
                        FullMissionLogPanel(logs = uiState.station.logs)
                    }
                }
            }

            // 4. Compact Log Ticker only on Map tab
            if (uiState.selectedTab == GameTab.MAP) {
                CompactLogPanel(logs = uiState.station.logs.take(2))
            }

            // 5. Bottom Simulation Control Dock
            SimulationControlDock(
                speed = uiState.speed,
                isActive = uiState.station.status == GameStatus.ACTIVE && uiState.station.activeCrisis == null,
                onSetSpeed = viewModel::onSetSpeed,
                onStepNextSol = viewModel::onStepNextSol
            )
        }
    }

    // Slot interaction bottom sheet
    val selectedSlot = uiState.selectedSlotIndex
    if (selectedSlot != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val existingModule = uiState.station.moduleAt(selectedSlot)

        ModalBottomSheet(
            onDismissRequest = viewModel::onDismissSlotSheet,
            sheetState = sheetState,
            containerColor = AetherColors.SpaceSurface,
            contentColor = AetherColors.TextPrimary
        ) {
            if (existingModule == null) {
                BuildModuleSheetContent(
                    slotIndex = selectedSlot,
                    availableAlloy = uiState.station.alloy.roundToInt(),
                    costProvider = viewModel::effectiveBuildCost,
                    onBuild = { type -> viewModel.onBuildModule(selectedSlot, type) }
                )
            } else {
                ManageModuleSheetContent(
                    module = existingModule,
                    availableAlloy = uiState.station.alloy.roundToInt(),
                    upgradeCost = viewModel.effectiveUpgradeCost(existingModule),
                    repairCost = viewModel.effectiveRepairCost(existingModule),
                    onUpgrade = { viewModel.onUpgradeModule(selectedSlot) },
                    onTogglePower = { viewModel.onTogglePower(selectedSlot) },
                    onRepair = { viewModel.onRepairModule(selectedSlot) },
                    onDemolish = { viewModel.onDemolishModule(selectedSlot) }
                )
            }
        }
    }

    // Narrative Crisis Event modal dialog
    val activeCrisis = uiState.station.activeCrisis
    if (!uiState.isLoading && activeCrisis != null && uiState.station.status == GameStatus.ACTIVE) {
        CrisisEventDialog(
            crisis = activeCrisis,
            station = uiState.station,
            onChoose = viewModel::onResolveCrisis
        )
    }

    // Victory / Defeat dialog
    if (!uiState.isLoading && uiState.station.status != GameStatus.ACTIVE) {
        ExpeditionOutcomeDialog(
            stationName = uiState.station.stationName,
            status = uiState.station.status,
            sols = uiState.station.currentSol,
            crew = uiState.station.crewCount,
            techs = uiState.station.researchedTechIds.size,
            hull = uiState.station.hullIntegrity.roundToInt(),
            score = uiState.finalScore ?: 0,
            onRestart = viewModel::onRestartScenario,
            onBackToHome = onBackToHome
        )
    }
}

@Composable
private fun InGameTabStrip(
    selectedTab: GameTab,
    techCount: Int,
    onSelectTab: (GameTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AetherColors.SpaceSurface)
            .border(width = 1.dp, color = AetherColors.SpaceBorder)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GameTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val title = if (tab == GameTab.TECH) "Наука $techCount/12" else tab.label
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (selected) AetherColors.CyanAccent.copy(alpha = 0.2f) else AetherColors.SpaceSurfaceElevated
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) AetherColors.CyanAccent else AetherColors.SpaceBorder,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 7.dp, horizontal = 4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) AetherColors.CyanAccent else AetherColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FullMissionLogPanel(logs: List<LogEntry>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherColors.SpaceDeep)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(logs) { entry ->
            val dotColor = when (entry.severity) {
                LogSeverity.INFO -> AetherColors.SkyAccent
                LogSeverity.SUCCESS -> AetherColors.EmeraldOk
                LogSeverity.WARNING -> AetherColors.AmberWarn
                LogSeverity.CRITICAL -> AetherColors.CrimsonAlert
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(AetherColors.SpaceSurface)
                    .border(1.dp, dotColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "СОЛ ${entry.sol}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = dotColor
                    )
                    Text(
                        text = entry.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun CrisisEventDialog(
    crisis: CrisisEvent,
    station: StationState,
    onChoose: (String) -> Unit
) {
    val accent = Color(crisis.category.accentHex)

    AlertDialog(
        onDismissRequest = {},
        containerColor = AetherColors.SpaceSurface,
        titleContentColor = AetherColors.TextPrimary,
        textContentColor = AetherColors.TextSecondary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = crisis.category.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                Text(
                    text = crisis.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = crisis.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AetherColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                crisis.choices.forEach { choice ->
                    val affordable = isChoiceAffordable(choice, station)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (affordable) AetherColors.SpaceSurfaceElevated else AetherColors.SpaceDeep.copy(alpha = 0.6f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (affordable) accent.copy(alpha = 0.55f) else AetherColors.SpaceBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = affordable) { onChoose(choice.id) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = choice.label,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (affordable) AetherColors.TextPrimary else AetherColors.TextMuted
                        )
                        Text(
                            text = if (affordable) choice.effectPreview else "${choice.effectPreview} (недостаточно ресурсов)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (affordable) accent else AetherColors.CrimsonAlert
                        )
                    }
                }
            }
        },
        confirmButton = {}
    )
}

private fun isChoiceAffordable(choice: CrisisChoice, station: StationState): Boolean {
    return station.alloy >= choice.requiredAlloy &&
        station.science >= choice.requiredScience &&
        station.water >= choice.requiredWater &&
        station.food >= choice.requiredFood &&
        station.energyStorage >= choice.requiredEnergy
}

@Composable
private fun CompactLogPanel(logs: List<LogEntry>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AetherColors.SpaceSurface.copy(alpha = 0.92f))
            .border(width = 1.dp, color = AetherColors.SpaceBorder)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        logs.forEach { entry ->
            val dotColor = when (entry.severity) {
                LogSeverity.INFO -> AetherColors.SkyAccent
                LogSeverity.SUCCESS -> AetherColors.EmeraldOk
                LogSeverity.WARNING -> AetherColors.AmberWarn
                LogSeverity.CRITICAL -> AetherColors.CrimsonAlert
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "[С${entry.sol}] ${entry.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (entry.severity == LogSeverity.CRITICAL) AetherColors.CrimsonAlert else AetherColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SimulationControlDock(
    speed: SimulationSpeed,
    isActive: Boolean,
    onSetSpeed: (SimulationSpeed) -> Unit,
    onStepNextSol: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AetherColors.SpaceSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SpeedButton(
                selected = speed == SimulationSpeed.PAUSED,
                onClick = { onSetSpeed(SimulationSpeed.PAUSED) },
                content = {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = "Пауза",
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            SpeedButton(
                selected = speed == SimulationSpeed.NORMAL_1X,
                enabled = isActive,
                onClick = { onSetSpeed(SimulationSpeed.NORMAL_1X) },
                content = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Темп 1x",
                            modifier = Modifier.size(18.dp)
                        )
                        Text("1×", style = MaterialTheme.typography.labelMedium)
                    }
                }
            )
            SpeedButton(
                selected = speed == SimulationSpeed.FAST_2X,
                enabled = isActive,
                onClick = { onSetSpeed(SimulationSpeed.FAST_2X) },
                content = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Темп 2x",
                            modifier = Modifier.size(18.dp)
                        )
                        Text("2×", style = MaterialTheme.typography.labelMedium)
                    }
                }
            )
        }

        Button(
            onClick = onStepNextSol,
            enabled = isActive,
            colors = ButtonDefaults.buttonColors(
                containerColor = AetherColors.CyanAccent,
                contentColor = AetherColors.SpaceDeep
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "+1 СОЛ",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun SpeedButton(
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val container = if (selected) AetherColors.CyanAccent.copy(alpha = 0.22f) else AetherColors.SpaceSurfaceElevated
    val contentColor = if (selected) AetherColors.CyanAccent else AetherColors.TextSecondary

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier.height(40.dp)
    ) {
        content()
    }
}

@Composable
private fun BuildModuleSheetContent(
    slotIndex: Int,
    availableAlloy: Int,
    costProvider: (ModuleType) -> Int,
    onBuild: (ModuleType) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<ModuleCategory?>(null) }
    val categories = remember {
        listOf(
            ModuleCategory.POWER,
            ModuleCategory.LIFE_SUPPORT,
            ModuleCategory.CREW,
            ModuleCategory.INDUSTRY,
            ModuleCategory.DEFENSE
        )
    }
    val modules = remember(selectedCategory) {
        ModuleType.buildableModules.filter { selectedCategory == null || it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Постройка в слоте #$slotIndex",
                style = MaterialTheme.typography.headlineSmall,
                color = AetherColors.TextPrimary
            )
            Text(
                text = "🔩 $availableAlloy",
                style = MaterialTheme.typography.titleMedium,
                color = AetherColors.AmberWarn
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("Все") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AetherColors.CyanAccent.copy(alpha = 0.2f),
                    selectedLabelColor = AetherColors.CyanAccent
                )
            )
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = categoryAccentColor(cat).copy(alpha = 0.2f),
                        selectedLabelColor = categoryAccentColor(cat)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(modules, key = { it.name }) { type ->
                val cost = costProvider(type)
                val canAfford = availableAlloy >= cost
                val accent = categoryAccentColor(type.category)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AetherColors.SpaceSurfaceElevated)
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${type.title} [${type.shortCode}]",
                                style = MaterialTheme.typography.titleMedium,
                                color = AetherColors.TextPrimary
                            )
                            Text(
                                text = type.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = AetherColors.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onBuild(type) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = AetherColors.SpaceDeep
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$cost 🔩",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = buildEffectsSummary(type, level = 1),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun ManageModuleSheetContent(
    module: StationModule,
    availableAlloy: Int,
    upgradeCost: Int,
    repairCost: Int,
    onUpgrade: () -> Unit,
    onTogglePower: () -> Unit,
    onRepair: () -> Unit,
    onDemolish: () -> Unit
) {
    val accent = categoryAccentColor(module.type.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = module.type.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "Слот #${module.slotIndex} · Уровень ${module.level}/${StationModule.MAX_LEVEL} · " +
                        if (module.isPowered) "Питание ВКЛ" else "Питание ВЫКЛ",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (module.isPowered) accent else AetherColors.CrimsonAlert
                )
            }
            Text(
                text = "🔩 $availableAlloy",
                style = MaterialTheme.typography.titleMedium,
                color = AetherColors.AmberWarn
            )
        }

        Text(
            text = module.type.description,
            style = MaterialTheme.typography.bodyMedium,
            color = AetherColors.TextSecondary
        )

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Целостность отсека",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherColors.TextSecondary
                )
                Text(
                    text = "${module.healthPercent.roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (module.healthPercent < 60f) AetherColors.AmberWarn else AetherColors.EmeraldOk
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (module.healthPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = if (module.healthPercent < 60f) AetherColors.AmberWarn else accent,
                trackColor = AetherColors.SpaceBorder
            )
        }

        Text(
            text = "Показатели: ${buildEffectsSummary(module.type, module.level)}",
            style = MaterialTheme.typography.labelMedium,
            color = accent
        )

        if (!module.isCore) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onUpgrade,
                    enabled = module.canUpgrade && availableAlloy >= upgradeCost,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AetherColors.CyanAccent,
                        contentColor = AetherColors.SpaceDeep
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (module.canUpgrade) "Ур.${module.level + 1} ($upgradeCost 🔩)" else "Макс. ур.",
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onTogglePower,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (module.isPowered) "Отключить" else "Включить", maxLines = 1)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRepair,
                    enabled = module.needsRepair && availableAlloy >= repairCost,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (module.needsRepair) "Ремонт ($repairCost 🔩)" else "Исправен",
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onDemolish,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AetherColors.CrimsonAlert),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Снос (+${module.type.refundOnDemolish(module.level)} 🔩)",
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpeditionOutcomeDialog(
    stationName: String,
    status: GameStatus,
    sols: Int,
    crew: Int,
    techs: Int,
    hull: Int,
    score: Int,
    onRestart: () -> Unit,
    onBackToHome: () -> Unit
) {
    val isVictory = status == GameStatus.VICTORY
    val title = if (isVictory) "Миссия выполнена!" else "Экспедиция прервана"
    val description = when (status) {
        GameStatus.VICTORY -> "Станция «$stationName» успешно выполнила задачу миссии и закреплена на орбите!"
        GameStatus.DEFEAT_OXYGEN -> "Запасы кислорода иссякли на 3 сола подряд. Системы жизнеобеспечения остановлены."
        GameStatus.DEFEAT_MORALE -> "Экипаж потерял доверие к командованию и инициировал эвакуацию."
        GameStatus.DEFEAT_HULL -> "Критические повреждения корпуса привели к разгерметизации станции."
        GameStatus.ACTIVE -> ""
    }

    AlertDialog(
        onDismissRequest = {},
        containerColor = AetherColors.SpaceSurface,
        titleContentColor = if (isVictory) AetherColors.EmeraldOk else AetherColors.CrimsonAlert,
        textContentColor = AetherColors.TextSecondary,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(description, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Пройдено солов: $sols\nФинальный экипаж: $crew чел.\nИзучено технологий: $techs/12\nЦелостность корпуса: $hull%\nИтоговый счёт: $score очков",
                    style = MaterialTheme.typography.labelMedium,
                    color = AetherColors.TextPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onBackToHome) {
                Text("В центр", color = AetherColors.TextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = onRestart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AetherColors.CyanAccent,
                    contentColor = AetherColors.SpaceDeep
                )
            ) {
                Text("Перезапустить")
            }
        }
    )
}

private fun buildEffectsSummary(type: ModuleType, level: Int): String {
    val outMul = type.outputMultiplier(level)
    val powMul = type.powerConsumptionMultiplier(level)
    val parts = mutableListOf<String>()

    if (type.energyDelta != 0f) {
        val e = if (type.energyDelta > 0f) type.energyDelta * outMul else type.energyDelta * powMul
        val sign = if (e > 0) "+" else ""
        parts += "${sign}${e.roundToInt()} ⚡"
    }
    if (type.oxygenDelta != 0f) {
        val v = if (type.oxygenDelta > 0f) type.oxygenDelta * outMul else type.oxygenDelta
        parts += "${if (v > 0) "+" else ""}${v.roundToInt()} 💨"
    }
    if (type.waterDelta != 0f) {
        val v = if (type.waterDelta > 0f) type.waterDelta * outMul else type.waterDelta
        parts += "${if (v > 0) "+" else ""}${v.roundToInt()} 💧"
    }
    if (type.foodDelta != 0f) {
        parts += "+${(type.foodDelta * outMul).roundToInt()} 🌱"
    }
    if (type.alloyDelta != 0f) {
        parts += "+${(type.alloyDelta * outMul).roundToInt()} 🔩"
    }
    if (type.scienceDelta != 0f) {
        parts += "+${(type.scienceDelta * outMul).roundToInt()} 🔬"
    }
    if (type.moraleDelta != 0f) {
        parts += "+${type.moraleDelta.roundToInt()}% 🧠"
    }
    if (type.crewCapacityBonus > 0) {
        val cap = if (type == ModuleType.COMMAND_CORE) type.crewCapacityBonus else type.crewCapacityBonus * level
        parts += "+$cap 👥"
    }
    if (type.hullRegenDelta > 0f) {
        parts += "+${(type.hullRegenDelta * outMul).roundToInt()}% 🛡️"
    }
    return parts.joinToString("  ·  ")
}

package com.bovorstudio.aetherstation.ui.screens.slots

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.SaveSlotSummary
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SaveSlotsScreen(
    authRepository: AuthRepository,
    gameRepository: GameRepository,
    onBack: () -> Unit,
    onLoadSlot: (Int) -> Unit,
    onCreateInSlot: (Int) -> Unit
) {
    val commander by authRepository.observeActiveCommander().collectAsStateWithLifecycle(initialValue = null)
    val slots by remember(commander?.id) {
        commander?.id?.let { gameRepository.observeSaveSlots(it) } ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var slotPendingDelete by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherColors.SpaceDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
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
                    text = "Слоты сохранений",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "Автосохранение каждого сола в Room SQLite",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            (1..3).forEach { slotNum ->
                val summary = slots.find { it.slotNumber == slotNum }
                if (summary != null) {
                    OccupiedSlotCard(
                        summary = summary,
                        onLoad = { onLoadSlot(slotNum) },
                        onDelete = { slotPendingDelete = slotNum }
                    )
                } else {
                    EmptySlotCard(
                        slotNumber = slotNum,
                        onCreate = { onCreateInSlot(slotNum) }
                    )
                }
            }
        }
    }

    val deleteTarget = slotPendingDelete
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { slotPendingDelete = null },
            containerColor = AetherColors.SpaceSurface,
            titleContentColor = AetherColors.TextPrimary,
            textContentColor = AetherColors.TextSecondary,
            title = { Text("Удалить слот #$deleteTarget?") },
            text = { Text("Все модули, телеметрия и бортжурнал этой станции будут безвозвратно удалены из базы данных.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cmdId = commander?.id
                        slotPendingDelete = null
                        if (cmdId != null) {
                            scope.launch { gameRepository.deleteSlot(cmdId, deleteTarget) }
                        }
                    }
                ) {
                    Text("Удалить", color = AetherColors.CrimsonAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { slotPendingDelete = null }) {
                    Text("Отмена", color = AetherColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun OccupiedSlotCard(
    summary: SaveSlotSummary,
    onLoad: () -> Unit,
    onDelete: () -> Unit
) {
    val scenario = ScenarioCatalog.byId(summary.scenarioId)
    val accent = Color(scenario.horizonColorHex)
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    val statusText = when (summary.status) {
        GameStatus.ACTIVE -> "В ПРОЦЕССЕ"
        GameStatus.VICTORY -> "ПОБЕДА"
        else -> "АВАРИЯ"
    }
    val statusColor = when (summary.status) {
        GameStatus.ACTIVE -> AetherColors.CyanAccent
        GameStatus.VICTORY -> AetherColors.EmeraldOk
        else -> AetherColors.CrimsonAlert
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AetherColors.SpaceSurface)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "СЛОТ #${summary.slotNumber} · ${scenario.orbitLabel.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = summary.stationName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = statusColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(statusColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        val progress = (summary.currentSol.toFloat() / summary.targetSols.coerceAtLeast(1)).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = accent,
            trackColor = AetherColors.SpaceBorder
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Сол ${summary.currentSol}/${summary.targetSols} · 👥 ${summary.crewCount} · 🛡️ ${summary.hullIntegrity.roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = AetherColors.TextPrimary
            )
            Text(
                text = formatter.format(Date(summary.updatedAt)),
                style = MaterialTheme.typography.labelSmall,
                color = AetherColors.TextMuted
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoad,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AetherColors.CyanAccent,
                    contentColor = AetherColors.SpaceDeep
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Загрузить")
            }

            OutlinedButton(
                onClick = onDelete,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AetherColors.CrimsonAlert),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = "Удалить", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun EmptySlotCard(
    slotNumber: Int,
    onCreate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AetherColors.SpaceSurface.copy(alpha = 0.65f))
            .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(16.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "СЛОТ #$slotNumber — СВОБОДЕН",
            style = MaterialTheme.typography.titleSmall,
            color = AetherColors.TextSecondary
        )
        OutlinedButton(
            onClick = onCreate,
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = AetherColors.CyanAccent)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Начать экспедицию в слоте #$slotNumber", color = AetherColors.CyanAccent)
        }
    }
}

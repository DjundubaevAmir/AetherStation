package com.bovorstudio.aetherstation.ui.screens.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bovorstudio.aetherstation.domain.engine.AchievementCatalog
import com.bovorstudio.aetherstation.domain.model.Achievement
import com.bovorstudio.aetherstation.domain.model.HighScore
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.flow.flowOf

@Composable
fun AchievementsScreen(
    authRepository: AuthRepository,
    gameRepository: GameRepository,
    onBack: () -> Unit
) {
    val commander by authRepository.observeActiveCommander().collectAsStateWithLifecycle(initialValue = null)
    val unlockedIds by remember(commander?.id) {
        commander?.id?.let { gameRepository.observeUnlockedAchievementIds(it) } ?: flowOf(emptySet())
    }.collectAsStateWithLifecycle(initialValue = emptySet())
    val highScores by gameRepository.observeHighScores().collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Achievements, 1 = Hall of Fame
    var filterScenarioId by remember { mutableStateOf<String?>(null) }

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
                    text = "Достижения и Зал славы",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "Открыто ${unlockedIds.size}/${AchievementCatalog.all.size} ачивок · ${highScores.size} записей рекордов",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextSecondary
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AetherColors.SpaceSurface,
            contentColor = AetherColors.CyanAccent
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Достижения (${unlockedIds.size}/15)") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Зал славы") }
            )
        }

        if (selectedTab == 0) {
            AchievementsTabContent(unlockedIds = unlockedIds)
        } else {
            HallOfFameTabContent(
                highScores = highScores,
                filterScenarioId = filterScenarioId,
                onSelectScenario = { filterScenarioId = it }
            )
        }
    }
}

@Composable
private fun AchievementsTabContent(unlockedIds: Set<String>) {
    val total = AchievementCatalog.all.size
    val progress = unlockedIds.size.toFloat() / total.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Overall progress banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AetherColors.SpaceSurface)
                .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Прогресс наград командира",
                    style = MaterialTheme.typography.titleSmall,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = AetherColors.CyanAccent
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = AetherColors.CyanAccent,
                trackColor = AetherColors.SpaceBorder
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AchievementCatalog.all, key = { it.id }) { ach ->
                AchievementRowCard(
                    achievement = ach,
                    unlocked = ach.id in unlockedIds
                )
            }
        }
    }
}

@Composable
private fun AchievementRowCard(
    achievement: Achievement,
    unlocked: Boolean
) {
    val accent = Color(achievement.accentHex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (unlocked) accent.copy(alpha = 0.11f) else AetherColors.SpaceSurface)
            .border(
                width = 1.dp,
                color = if (unlocked) accent.copy(alpha = 0.6f) else AetherColors.SpaceBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (unlocked) accent.copy(alpha = 0.22f) else AetherColors.SpaceSurfaceElevated)
                .border(1.5.dp, if (unlocked) accent else AetherColors.SpaceBorder, CircleShape)
        ) {
            Text(
                text = achievement.badgeCode,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (unlocked) accent else AetherColors.TextMuted
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = achievement.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) AetherColors.TextPrimary else AetherColors.TextSecondary
            )
            Text(
                text = achievement.description,
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextMuted
            )
        }
        Icon(
            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (unlocked) AetherColors.EmeraldOk else AetherColors.TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HallOfFameTabContent(
    highScores: List<HighScore>,
    filterScenarioId: String?,
    onSelectScenario: (String?) -> Unit
) {
    val filtered = remember(highScores, filterScenarioId) {
        highScores.filter { filterScenarioId == null || it.scenarioId == filterScenarioId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = filterScenarioId == null,
                onClick = { onSelectScenario(null) },
                label = { Text("Все орбиты") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AetherColors.CyanAccent.copy(alpha = 0.2f),
                    selectedLabelColor = AetherColors.CyanAccent
                )
            )
            ScenarioCatalog.all.forEach { sc ->
                val accent = Color(sc.horizonColorHex)
                FilterChip(
                    selected = filterScenarioId == sc.id,
                    onClick = { onSelectScenario(if (filterScenarioId == sc.id) null else sc.id) },
                    label = { Text(sc.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AetherColors.TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Записей пока нет.\nЗавершите экспедицию, чтобы попасть в Зал славы!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AetherColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filtered, key = { idx, item -> "${item.id}_$idx" }) { index, item ->
                    HighScoreCard(rank = index + 1, item = item)
                }
            }
        }
    }
}

@Composable
private fun HighScoreCard(rank: Int, item: HighScore) {
    val scenario = ScenarioCatalog.byId(item.scenarioId)
    val rankColor = when (rank) {
        1 -> AetherColors.AmberWarn
        2 -> Color(0xFFCBD5E1)
        3 -> Color(0xFFFB923C)
        else -> AetherColors.TextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AetherColors.SpaceSurface)
            .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = rankColor,
            modifier = Modifier.width(34.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${item.stationName} · ${item.commanderCallsign}",
                style = MaterialTheme.typography.titleSmall,
                color = AetherColors.TextPrimary
            )
            Text(
                text = "${scenario.title} · ${item.solsSurvived} сол. · 👥 ${item.finalCrew} · 🔬 ${item.techsUnlocked}",
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextSecondary
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${item.score}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AetherColors.CyanAccent
            )
            Text(
                text = if (item.isVictory) "ПОБЕДА" else "АВАРИЯ",
                style = MaterialTheme.typography.labelSmall,
                color = if (item.isVictory) AetherColors.EmeraldOk else AetherColors.CrimsonAlert
            )
        }
    }
}

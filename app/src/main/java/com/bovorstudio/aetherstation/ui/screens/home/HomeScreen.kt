package com.bovorstudio.aetherstation.ui.screens.home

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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bovorstudio.aetherstation.BuildConfig
import com.bovorstudio.aetherstation.domain.model.CommanderAvatars
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    authRepository: AuthRepository,
    gameRepository: GameRepository,
    onContinueSlot: (Int) -> Unit,
    onNewExpedition: () -> Unit,
    onOpenSaveSlots: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val commander by authRepository.observeActiveCommander().collectAsStateWithLifecycle(initialValue = null)
    val slots by remember(commander?.id) {
        commander?.id?.let { gameRepository.observeSaveSlots(it) } ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var lastSlotNum by remember { mutableIntStateOf(1) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        lastSlotNum = gameRepository.getLastActiveSlotNumber()
    }

    val continueSlot = remember(slots, lastSlotNum) {
        slots.find { it.slotNumber == lastSlotNum && it.status == GameStatus.ACTIVE }
            ?: slots.filter { it.status == GameStatus.ACTIVE }.maxByOrNull { it.updatedAt }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C1830), AetherColors.SpaceDeep)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BOVOR STUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                        color = AetherColors.CyanAccent
                    )
                    Text(
                        text = "ЦЕНТР УПРАВЛЕНИЯ",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = AetherColors.TextPrimary
                    )
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            authRepository.logout()
                            onLoggedOut()
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Сменить профиль",
                        tint = AetherColors.TextSecondary
                    )
                }
            }

            // Commander profile card
            commander?.let { profile ->
                val avatar = CommanderAvatars.byId(profile.avatarId)
                val accent = Color(avatar.accentHex)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AetherColors.SpaceSurface)
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.2f))
                                .border(2.dp, accent, CircleShape)
                        ) {
                            Text(
                                text = avatar.code,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.callsign,
                                style = MaterialTheme.typography.headlineSmall,
                                color = AetherColors.TextPrimary
                            )
                            Text(
                                text = "Звание: ${profile.rankTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = accent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatTile("Миссии", "${profile.totalMissions}", Modifier.weight(1f))
                        ProfileStatTile("Победы", "${profile.totalVictories}", Modifier.weight(1f))
                        ProfileStatTile("Рекорд", "${profile.bestScore}", Modifier.weight(1f))
                    }
                }
            }

            // Continue active expedition CTA
            if (continueSlot != null) {
                val scenario = ScenarioCatalog.byId(continueSlot.scenarioId)
                val accent = Color(scenario.horizonColorHex)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.22f),
                                    AetherColors.SpaceSurfaceElevated
                                )
                            )
                        )
                        .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .clickable { onContinueSlot(continueSlot.slotNumber) }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ПРОДОЛЖИТЬ ЭКСПЕДИЦИЮ · СЛОТ #${continueSlot.slotNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = continueSlot.stationName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = AetherColors.TextPrimary
                            )
                            Text(
                                text = "${scenario.orbitLabel} · Сол ${continueSlot.currentSol}/${continueSlot.targetSols} · 👥 ${continueSlot.crewCount} · 🛡️ ${continueSlot.hullIntegrity.roundToInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = AetherColors.TextSecondary
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(accent)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Продолжить",
                                tint = AetherColors.SpaceDeep,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Primary New Expedition button
            Button(
                onClick = onNewExpedition,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AetherColors.CyanAccent,
                    contentColor = AetherColors.SpaceDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "НОВАЯ ЭКСПЕДИЦИЯ (4 ОРБИТЫ)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Navigation menu items
            MenuCardItem(
                icon = Icons.Rounded.FolderOpen,
                accent = AetherColors.AmberWarn,
                title = "Слоты сохранений (${slots.size}/3)",
                subtitle = "Загрузка, обзор прогресса и очистка слотов",
                onClick = onOpenSaveSlots
            )

            MenuCardItem(
                icon = Icons.Rounded.EmojiEvents,
                accent = AetherColors.EmeraldOk,
                title = "Достижения и Зал славы",
                subtitle = "15 наград командира и таблица рекордов по орбитам",
                onClick = onOpenAchievements
            )

            MenuCardItem(
                icon = Icons.Rounded.Settings,
                accent = AetherColors.SkyAccent,
                title = "Настройки симуляции",
                subtitle = "Темп по умолчанию, подсказки, управление профилем",
                onClick = onOpenSettings
            )

            MenuCardItem(
                icon = Icons.Rounded.Info,
                accent = AetherColors.VioletTech,
                title = "О приложении",
                subtitle = "Bovor Studio · Авторы проекта и стек технологий",
                onClick = onOpenAbout
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "AetherStation v${BuildConfig.VERSION_NAME} · ${BuildConfig.APPLICATION_ID}",
                style = MaterialTheme.typography.labelSmall,
                color = AetherColors.TextMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun ProfileStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AetherColors.SpaceSurfaceElevated)
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = AetherColors.TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AetherColors.TextSecondary
        )
    }
}

@Composable
private fun MenuCardItem(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AetherColors.SpaceSurface)
            .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AetherColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextSecondary
            )
        }
    }
}

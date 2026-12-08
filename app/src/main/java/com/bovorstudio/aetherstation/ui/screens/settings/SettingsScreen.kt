package com.bovorstudio.aetherstation.ui.screens.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bovorstudio.aetherstation.domain.model.UserSettings
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.SettingsRepository
import com.bovorstudio.aetherstation.ui.screens.game.SimulationSpeed
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository,
    authRepository: AuthRepository,
    onBack: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val settings by settingsRepository.observeSettings().collectAsStateWithLifecycle(initialValue = UserSettings())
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
                    text = "Настройки",
                    style = MaterialTheme.typography.headlineSmall,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "Сохраняются в Jetpack DataStore",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Default speed card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AetherColors.SpaceSurface)
                    .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Стартовый темп симуляции",
                    style = MaterialTheme.typography.titleMedium,
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "Выбирается автоматически при загрузке станции",
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherColors.TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SimulationSpeed.entries.forEach { speed ->
                        FilterChip(
                            selected = settings.defaultSpeedName == speed.name,
                            onClick = { scope.launch { settingsRepository.setDefaultSpeed(speed.name) } },
                            label = { Text(speed.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AetherColors.CyanAccent.copy(alpha = 0.2f),
                                selectedLabelColor = AetherColors.CyanAccent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Toggles card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AetherColors.SpaceSurface)
                    .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SettingToggleRow(
                    title = "Тактильный отклик",
                    subtitle = "Лёгкая вибрация при постройке и переключении систем",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { scope.launch { settingsRepository.setHapticsEnabled(it) } }
                )

                SettingToggleRow(
                    title = "Подсказки на карте станции",
                    subtitle = "Отображать строку подсказки поверх Canvas-схемы",
                    checked = settings.hintsEnabled,
                    onCheckedChange = { scope.launch { settingsRepository.setHintsEnabled(it) } }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    scope.launch {
                        authRepository.logout()
                        onLoggedOut()
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AetherColors.CrimsonAlert),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выйти из профиля командира")
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AetherColors.SpaceDeep,
                checkedTrackColor = AetherColors.CyanAccent
            )
        )
    }
}

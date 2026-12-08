package com.bovorstudio.aetherstation.ui.screens.about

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bovorstudio.aetherstation.BuildConfig
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dedicated "О приложении" screen fulfilling TZ requirement 2.2
 * with Bovor Studio identity and authors Джундубаев Амир & Таубаев Бекзат.
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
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
            Text(
                text = "О приложении",
                style = MaterialTheme.typography.headlineSmall,
                color = AetherColors.TextPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Studio Emblem + App title
            Canvas(modifier = Modifier.size(92.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.42f
                drawCircle(
                    color = AetherColors.CyanAccent.copy(alpha = 0.25f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val a = (-90.0 + i * 60.0) * PI / 180.0
                        val px = center.x + (r * 0.65f) * cos(a).toFloat()
                        val py = center.y + (r * 0.65f) * sin(a).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(hex, color = AetherColors.SpaceSurfaceElevated)
                drawPath(hex, color = AetherColors.CyanAccent, style = Stroke(width = 2.5.dp.toPx()))
                drawCircle(color = AetherColors.CyanAccent, radius = r * 0.22f, center = center)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "AETHERSTATION",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        letterSpacing = 2.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = AetherColors.TextPrimary
                )
                Text(
                    text = "BOVOR STUDIO · v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AetherColors.CyanAccent
                )
            }

            // Description card
            InfoSectionCard(title = "О проекте") {
                Text(
                    text = "AetherStation — научно-фантастическая стратегия управления орбитальной станцией. Проектируйте отсеки на интерактивной 13-слотовой схеме, удерживайте баланс энергии, кислорода, воды, провизии и морали, осваивайте 4 орбитальных сценария и развивайте комплекс до полной автономности.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AetherColors.TextSecondary
                )
            }

            // Authors card (mandatory by ТЗ п. 2.2)
            InfoSectionCard(title = "Авторы проекта (дуо)") {
                AuthorBadgeRow(
                    initials = "ДА",
                    name = "Джундубаев Амир",
                    role = "Соавтор · Bovor Studio",
                    accent = AetherColors.CyanAccent
                )
                Spacer(modifier = Modifier.height(10.dp))
                AuthorBadgeRow(
                    initials = "ТБ",
                    name = "Таубаев Бекзат",
                    role = "Соавтор · Bovor Studio",
                    accent = AetherColors.AmberWarn
                )
            }

            // Tech & Identity card
            InfoSectionCard(title = "Технические сведения") {
                TechKeyValue("Студия", "Bovor Studio")
                TechKeyValue("Application ID", BuildConfig.APPLICATION_ID)
                TechKeyValue("Версия", "${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
                TechKeyValue("Архитектура", "Clean Architecture + MVVM")
                TechKeyValue("UI & Графика", "Jetpack Compose, Material 3, Canvas")
                TechKeyValue("Хранение данных", "Room (SQLite) + Jetpack DataStore")
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Курсовая работа по дисциплине\n«Разработка мобильных приложений» · Satbayev University",
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InfoSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AetherColors.SpaceSurface)
            .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = AetherColors.CyanAccent
        )
        content()
    }
}

@Composable
private fun AuthorBadgeRow(
    initials: String,
    name: String,
    role: String,
    accent: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f))
                .border(1.5.dp, accent, CircleShape)
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = AetherColors.TextPrimary
            )
            Text(
                text = role,
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextSecondary
            )
        }
    }
}

@Composable
private fun TechKeyValue(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.bodySmall,
            color = AetherColors.TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = AetherColors.TextPrimary
        )
    }
}

package com.bovorstudio.aetherstation.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bovorstudio.aetherstation.domain.model.CommanderAvatars
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.AuthResult
import com.bovorstudio.aetherstation.ui.theme.AetherColors
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    authRepository: AuthRepository,
    onAuthenticated: () -> Unit
) {
    val existingCommanders by authRepository.observeAllCommanders().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Register, 1 = Login
    var callsign by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedAvatarId by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Default to Login tab if commanders already exist and user hasn't typed yet
    var initializedTab by remember { mutableStateOf(false) }
    if (!initializedTab && existingCommanders.isNotEmpty()) {
        selectedTab = 1
        callsign = existingCommanders.first().callsign
        initializedTab = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B162C), AetherColors.SpaceDeep)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "BOVOR STUDIO",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 4.sp),
                color = AetherColors.CyanAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "AETHERSTATION",
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 2.5.sp),
                color = AetherColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Идентификация командира орбитального сектора",
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main auth card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AetherColors.SpaceSurface)
                    .border(1.dp, AetherColors.SpaceBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = AetherColors.SpaceSurfaceElevated,
                    contentColor = AetherColors.CyanAccent,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            errorMessage = null
                        },
                        text = { Text("Новый профиль") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            errorMessage = null
                        },
                        text = { Text("Вход") }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (selectedTab == 1 && existingCommanders.isNotEmpty()) {
                    Text(
                        text = "Сохранённые профили на устройстве:",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        existingCommanders.forEach { profile ->
                            FilterChip(
                                selected = callsign.equals(profile.callsign, ignoreCase = true),
                                onClick = {
                                    callsign = profile.callsign
                                    errorMessage = null
                                },
                                label = { Text(profile.callsign) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AetherColors.CyanAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = AetherColors.CyanAccent
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AetherColors.CyanAccent,
                    unfocusedBorderColor = AetherColors.SpaceBorder,
                    focusedLabelColor = AetherColors.CyanAccent,
                    unfocusedLabelColor = AetherColors.TextSecondary,
                    focusedTextColor = AetherColors.TextPrimary,
                    unfocusedTextColor = AetherColors.TextPrimary
                )

                OutlinedTextField(
                    value = callsign,
                    onValueChange = {
                        callsign = it
                        errorMessage = null
                    },
                    label = { Text("Позывной командира") },
                    placeholder = { Text("Например, Commander_Amir") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Код доступа (пароль)") },
                    placeholder = { Text("Минимум 4 символа") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Показать пароль",
                                tint = AetherColors.TextSecondary
                            )
                        }
                    },
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedTab == 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Выберите эмблему командира:",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CommanderAvatars.all.forEach { avatar ->
                            val accent = Color(avatar.accentHex)
                            val isSelected = selectedAvatarId == avatar.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { selectedAvatarId = avatar.id }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) accent.copy(alpha = 0.25f) else AetherColors.SpaceSurfaceElevated
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) accent else AetherColors.SpaceBorder,
                                            shape = CircleShape
                                        )
                                ) {
                                    Text(
                                        text = avatar.code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) accent else AetherColors.TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = avatar.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) AetherColors.TextPrimary else AetherColors.TextMuted
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherColors.CrimsonAlert,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AetherColors.CrimsonAlert.copy(alpha = 0.12f))
                            .padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (isSubmitting) return@Button
                        isSubmitting = true
                        scope.launch {
                            val result = if (selectedTab == 0) {
                                authRepository.register(callsign, password, selectedAvatarId)
                            } else {
                                authRepository.login(callsign, password)
                            }
                            isSubmitting = false
                            when (result) {
                                is AuthResult.Success -> onAuthenticated()
                                is AuthResult.Error -> errorMessage = result.message
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AetherColors.CyanAccent,
                        contentColor = AetherColors.SpaceDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (selectedTab == 0) "Создать профиль командира" else "Войти в центр управления",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Все профили и сохранения хранятся локально в Room (SQLite)\nс криптографическим хешированием паролей SHA-256.",
                style = MaterialTheme.typography.bodySmall,
                color = AetherColors.TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

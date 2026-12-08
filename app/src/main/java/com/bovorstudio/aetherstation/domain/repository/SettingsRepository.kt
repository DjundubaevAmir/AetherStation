package com.bovorstudio.aetherstation.domain.repository

import com.bovorstudio.aetherstation.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>
    suspend fun setDefaultSpeed(speedName: String)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setHintsEnabled(enabled: Boolean)
}

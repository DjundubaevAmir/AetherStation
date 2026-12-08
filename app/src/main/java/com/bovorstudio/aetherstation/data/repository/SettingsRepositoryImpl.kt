package com.bovorstudio.aetherstation.data.repository

import com.bovorstudio.aetherstation.data.local.PreferencesManager
import com.bovorstudio.aetherstation.domain.model.UserSettings
import com.bovorstudio.aetherstation.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val preferences: PreferencesManager
) : SettingsRepository {

    override fun observeSettings(): Flow<UserSettings> = preferences.settingsFlow

    override suspend fun setDefaultSpeed(speedName: String) {
        preferences.setDefaultSpeed(speedName)
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        preferences.setHapticsEnabled(enabled)
    }

    override suspend fun setHintsEnabled(enabled: Boolean) {
        preferences.setHintsEnabled(enabled)
    }
}

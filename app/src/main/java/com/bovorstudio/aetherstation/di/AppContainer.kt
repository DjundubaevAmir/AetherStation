package com.bovorstudio.aetherstation.di

import android.content.Context
import com.bovorstudio.aetherstation.data.local.AetherDatabase
import com.bovorstudio.aetherstation.data.local.PreferencesManager
import com.bovorstudio.aetherstation.data.repository.AuthRepositoryImpl
import com.bovorstudio.aetherstation.data.repository.GameRepositoryImpl
import com.bovorstudio.aetherstation.data.repository.SettingsRepositoryImpl
import com.bovorstudio.aetherstation.domain.engine.SimulationEngine
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import com.bovorstudio.aetherstation.domain.repository.SettingsRepository

class AppContainer(context: Context) {
    val database: AetherDatabase = AetherDatabase.create(context)
    val preferences: PreferencesManager = PreferencesManager(context)
    val simulationEngine: SimulationEngine = SimulationEngine()

    val authRepository: AuthRepository = AuthRepositoryImpl(
        commanderDao = database.commanderDao(),
        preferences = preferences
    )

    val gameRepository: GameRepository = GameRepositoryImpl(
        saveSlotDao = database.saveSlotDao(),
        commanderDao = database.commanderDao(),
        progressDao = database.progressDao(),
        preferences = preferences,
        engine = simulationEngine
    )

    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(
        preferences = preferences
    )
}

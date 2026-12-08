package com.bovorstudio.aetherstation.domain.model

data class SaveSlotSummary(
    val slotNumber: Int,
    val stationName: String,
    val scenarioId: String,
    val currentSol: Int,
    val targetSols: Int,
    val crewCount: Int,
    val hullIntegrity: Float,
    val status: GameStatus,
    val updatedAt: Long
)

data class HighScore(
    val id: Long = 0,
    val commanderId: Long,
    val commanderCallsign: String,
    val scenarioId: String,
    val stationName: String,
    val solsSurvived: Int,
    val finalCrew: Int,
    val techsUnlocked: Int,
    val score: Int,
    val isVictory: Boolean,
    val achievedAt: Long = System.currentTimeMillis()
)

data class UserSettings(
    val defaultSpeedName: String = "PAUSED",
    val hapticsEnabled: Boolean = true,
    val hintsEnabled: Boolean = true
)

package com.bovorstudio.aetherstation.domain.repository

import com.bovorstudio.aetherstation.domain.model.HighScore
import com.bovorstudio.aetherstation.domain.model.SaveSlotSummary
import com.bovorstudio.aetherstation.domain.model.StationState
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun observeSaveSlots(commanderId: Long): Flow<List<SaveSlotSummary>>
    fun observeHighScores(): Flow<List<HighScore>>
    fun observeUnlockedAchievementIds(commanderId: Long): Flow<Set<String>>
    suspend fun unlockAchievements(commanderId: Long, candidateIds: Set<String>): List<String>
    suspend fun loadSlot(commanderId: Long, slotNumber: Int): StationState?
    suspend fun saveSlot(commanderId: Long, slotNumber: Int, state: StationState)
    suspend fun deleteSlot(commanderId: Long, slotNumber: Int)
    suspend fun recordExpeditionOutcome(commanderId: Long, callsign: String, state: StationState, score: Int)
    suspend fun getLastActiveSlotNumber(): Int
    suspend fun setLastActiveSlotNumber(slotNumber: Int)
}

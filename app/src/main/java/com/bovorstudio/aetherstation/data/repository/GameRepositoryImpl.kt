package com.bovorstudio.aetherstation.data.repository

import com.bovorstudio.aetherstation.data.local.PreferencesManager
import com.bovorstudio.aetherstation.data.local.dao.CommanderDao
import com.bovorstudio.aetherstation.data.local.dao.ProgressDao
import com.bovorstudio.aetherstation.data.local.dao.SaveSlotDao
import com.bovorstudio.aetherstation.data.local.entity.HighScoreEntity
import com.bovorstudio.aetherstation.data.local.entity.UnlockedAchievementEntity
import com.bovorstudio.aetherstation.data.mapper.GameMappers.toDomain
import com.bovorstudio.aetherstation.data.mapper.GameMappers.toEntity
import com.bovorstudio.aetherstation.data.mapper.GameMappers.toSlotEntity
import com.bovorstudio.aetherstation.data.mapper.GameMappers.toSummary
import com.bovorstudio.aetherstation.data.mapper.GameMappers.toTechEntity
import com.bovorstudio.aetherstation.domain.engine.SimulationEngine
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.HighScore
import com.bovorstudio.aetherstation.domain.model.SaveSlotSummary
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class GameRepositoryImpl(
    private val saveSlotDao: SaveSlotDao,
    private val commanderDao: CommanderDao,
    private val progressDao: ProgressDao,
    private val preferences: PreferencesManager,
    private val engine: SimulationEngine
) : GameRepository {

    override fun observeSaveSlots(commanderId: Long): Flow<List<SaveSlotSummary>> {
        return saveSlotDao.observeSlotsForCommander(commanderId).map { list ->
            list.map { it.toSummary() }
        }
    }

    override fun observeHighScores(): Flow<List<HighScore>> {
        return progressDao.observeTopHighScores().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeUnlockedAchievementIds(commanderId: Long): Flow<Set<String>> {
        return progressDao.observeAchievementIds(commanderId).map { it.toSet() }
    }

    override suspend fun unlockAchievements(
        commanderId: Long,
        candidateIds: Set<String>
    ): List<String> {
        if (candidateIds.isEmpty()) return emptyList()
        val existing = progressDao.observeAchievementIds(commanderId).first().toSet()
        val newlyUnlocked = candidateIds.filter { it !in existing }
        val now = System.currentTimeMillis()
        for (id in newlyUnlocked) {
            progressDao.insertAchievement(
                UnlockedAchievementEntity(
                    commanderId = commanderId,
                    achievementId = id,
                    unlockedAt = now
                )
            )
        }
        return newlyUnlocked
    }

    override suspend fun loadSlot(commanderId: Long, slotNumber: Int): StationState? {
        return saveSlotDao.getSlotWithDetails(commanderId, slotNumber)?.toDomain(engine)
    }

    override suspend fun saveSlot(commanderId: Long, slotNumber: Int, state: StationState) {
        val slotEntity = state.toSlotEntity(commanderId, slotNumber)
        val moduleEntities = state.modules.map { it.toEntity() }
        val techEntities = state.researchedTechIds.map { it.toTechEntity(state.currentSol) }
        val logEntities = state.logs.mapIndexed { idx, entry -> entry.toEntity(idx) }

        saveSlotDao.saveFullSlot(
            slot = slotEntity,
            modules = moduleEntities,
            techs = techEntities,
            logs = logEntities
        )
        preferences.setLastSlotNumber(slotNumber)
    }

    override suspend fun deleteSlot(commanderId: Long, slotNumber: Int) {
        saveSlotDao.deleteSlot(commanderId, slotNumber)
    }

    override suspend fun recordExpeditionOutcome(
        commanderId: Long,
        callsign: String,
        state: StationState,
        score: Int
    ) {
        val isVictory = state.status == GameStatus.VICTORY
        commanderDao.recordMissionStats(
            commanderId = commanderId,
            victoryIncrement = if (isVictory) 1 else 0,
            score = score
        )
        progressDao.insertHighScore(
            HighScoreEntity(
                commanderId = commanderId,
                commanderCallsign = callsign,
                scenarioId = state.scenario.id,
                stationName = state.stationName,
                solsSurvived = state.currentSol,
                finalCrew = state.crewCount,
                techsUnlocked = state.researchedTechIds.size,
                score = score,
                isVictory = isVictory,
                achievedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun getLastActiveSlotNumber(): Int = preferences.getLastSlotNumber()

    override suspend fun setLastActiveSlotNumber(slotNumber: Int) {
        preferences.setLastSlotNumber(slotNumber)
    }
}

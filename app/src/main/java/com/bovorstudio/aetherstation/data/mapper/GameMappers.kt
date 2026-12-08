package com.bovorstudio.aetherstation.data.mapper

import com.bovorstudio.aetherstation.data.local.entity.CommanderProfileEntity
import com.bovorstudio.aetherstation.data.local.entity.HighScoreEntity
import com.bovorstudio.aetherstation.data.local.entity.MissionLogEntity
import com.bovorstudio.aetherstation.data.local.entity.ResearchedTechEntity
import com.bovorstudio.aetherstation.data.local.entity.SaveSlotEntity
import com.bovorstudio.aetherstation.data.local.entity.SaveSlotWithDetails
import com.bovorstudio.aetherstation.data.local.entity.StationModuleEntity
import com.bovorstudio.aetherstation.domain.engine.SimulationEngine
import com.bovorstudio.aetherstation.domain.model.CommanderProfile
import com.bovorstudio.aetherstation.domain.model.GameStatus
import com.bovorstudio.aetherstation.domain.model.HighScore
import com.bovorstudio.aetherstation.domain.model.LogEntry
import com.bovorstudio.aetherstation.domain.model.LogSeverity
import com.bovorstudio.aetherstation.domain.model.ModuleType
import com.bovorstudio.aetherstation.domain.model.SaveSlotSummary
import com.bovorstudio.aetherstation.domain.model.ScenarioCatalog
import com.bovorstudio.aetherstation.domain.model.StationModule
import com.bovorstudio.aetherstation.domain.model.StationState
import com.bovorstudio.aetherstation.domain.model.TelemetryPoint
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object GameMappers {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun CommanderProfileEntity.toDomain(): CommanderProfile = CommanderProfile(
        id = id,
        callsign = callsign,
        avatarId = avatarId,
        totalMissions = totalMissions,
        totalVictories = totalVictories,
        bestScore = bestScore,
        createdAt = createdAt
    )

    fun SaveSlotEntity.toSummary(): SaveSlotSummary {
        val scenario = ScenarioCatalog.byId(scenarioId)
        val parsedStatus = runCatching { GameStatus.valueOf(status) }.getOrDefault(GameStatus.ACTIVE)
        return SaveSlotSummary(
            slotNumber = slotNumber,
            stationName = stationName,
            scenarioId = scenarioId,
            currentSol = currentSol,
            targetSols = scenario.targetSols,
            crewCount = crewCount,
            hullIntegrity = hullIntegrity,
            status = parsedStatus,
            updatedAt = updatedAt
        )
    }

    fun SaveSlotWithDetails.toDomain(engine: SimulationEngine): StationState {
        val scenario = ScenarioCatalog.byId(slot.scenarioId)
        val parsedStatus = runCatching { GameStatus.valueOf(slot.status) }.getOrDefault(GameStatus.ACTIVE)
        val domainModules = modules.mapNotNull { entity ->
            val type = runCatching { ModuleType.valueOf(entity.moduleType) }.getOrNull() ?: return@mapNotNull null
            StationModule(
                slotIndex = entity.slotIndex,
                type = type,
                level = entity.level,
                healthPercent = entity.healthPercent,
                isPowered = entity.isPowered
            )
        }
        val domainLogs = logs.sortedBy { it.orderIndex }.map { entity ->
            LogEntry(
                sol = entity.sol,
                severity = runCatching { LogSeverity.valueOf(entity.severity) }.getOrDefault(LogSeverity.INFO),
                message = entity.message
            )
        }
        val telemetryList = runCatching {
            json.decodeFromString<List<TelemetryPoint>>(slot.telemetryJson)
        }.getOrDefault(emptyList())

        val baseState = StationState(
            scenario = scenario,
            stationName = slot.stationName,
            currentSol = slot.currentSol,
            crewCount = slot.crewCount,
            crewCapacity = slot.crewCapacity,
            energyStorage = slot.energyStorage,
            maxEnergyStorage = slot.maxEnergyStorage,
            oxygen = slot.oxygen,
            water = slot.water,
            food = slot.food,
            morale = slot.morale,
            alloy = slot.alloy,
            science = slot.science,
            hullIntegrity = slot.hullIntegrity,
            zeroOxygenStreak = slot.zeroOxygenStreak,
            zeroMoraleStreak = slot.zeroMoraleStreak,
            modules = domainModules,
            researchedTechIds = techs.map { it.techId }.toSet(),
            telemetry = telemetryList,
            logs = domainLogs,
            status = parsedStatus
        )
        return baseState.copy(deltas = engine.calculateDeltas(baseState))
    }

    fun StationState.toSlotEntity(commanderId: Long, slotNumber: Int): SaveSlotEntity = SaveSlotEntity(
        commanderId = commanderId,
        slotNumber = slotNumber,
        stationName = stationName,
        scenarioId = scenario.id,
        currentSol = currentSol,
        crewCount = crewCount,
        crewCapacity = crewCapacity,
        energyStorage = energyStorage,
        maxEnergyStorage = maxEnergyStorage,
        oxygen = oxygen,
        water = water,
        food = food,
        morale = morale,
        alloy = alloy,
        science = science,
        hullIntegrity = hullIntegrity,
        zeroOxygenStreak = zeroOxygenStreak,
        zeroMoraleStreak = zeroMoraleStreak,
        telemetryJson = json.encodeToString(telemetry),
        status = status.name,
        updatedAt = System.currentTimeMillis()
    )

    fun StationModule.toEntity(): StationModuleEntity = StationModuleEntity(
        saveSlotId = 0,
        slotIndex = slotIndex,
        moduleType = type.name,
        level = level,
        healthPercent = healthPercent,
        isPowered = isPowered
    )

    fun String.toTechEntity(sol: Int): ResearchedTechEntity = ResearchedTechEntity(
        saveSlotId = 0,
        techId = this,
        unlockedAtSol = sol
    )

    fun LogEntry.toEntity(orderIndex: Int): MissionLogEntity = MissionLogEntity(
        saveSlotId = 0,
        sol = sol,
        severity = severity.name,
        message = message,
        orderIndex = orderIndex
    )

    fun HighScoreEntity.toDomain(): HighScore = HighScore(
        id = id,
        commanderId = commanderId,
        commanderCallsign = commanderCallsign,
        scenarioId = scenarioId,
        stationName = stationName,
        solsSurvived = solsSurvived,
        finalCrew = finalCrew,
        techsUnlocked = techsUnlocked,
        score = score,
        isVictory = isVictory,
        achievedAt = achievedAt
    )
}

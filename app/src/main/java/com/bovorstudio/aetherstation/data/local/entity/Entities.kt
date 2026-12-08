package com.bovorstudio.aetherstation.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "commander_profiles",
    indices = [Index(value = ["callsign"], unique = true)]
)
data class CommanderProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val callsign: String,
    val passwordHash: String,
    val avatarId: Int,
    val totalMissions: Int = 0,
    val totalVictories: Int = 0,
    val bestScore: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "save_slots",
    foreignKeys = [
        ForeignKey(
            entity = CommanderProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["commanderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["commanderId"]),
        Index(value = ["commanderId", "slotNumber"], unique = true)
    ]
)
data class SaveSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val commanderId: Long,
    val slotNumber: Int,
    val stationName: String,
    val scenarioId: String,
    val currentSol: Int,
    val crewCount: Int,
    val crewCapacity: Int,
    val energyStorage: Float,
    val maxEnergyStorage: Float,
    val oxygen: Float,
    val water: Float,
    val food: Float,
    val morale: Float,
    val alloy: Float,
    val science: Float,
    val hullIntegrity: Float,
    val zeroOxygenStreak: Int,
    val zeroMoraleStreak: Int,
    val telemetryJson: String,
    val status: String,
    val updatedAt: Long
)

@Entity(
    tableName = "station_modules",
    foreignKeys = [
        ForeignKey(
            entity = SaveSlotEntity::class,
            parentColumns = ["id"],
            childColumns = ["saveSlotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["saveSlotId"])]
)
data class StationModuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saveSlotId: Long,
    val slotIndex: Int,
    val moduleType: String,
    val level: Int,
    val healthPercent: Float,
    val isPowered: Boolean
)

@Entity(
    tableName = "researched_techs",
    foreignKeys = [
        ForeignKey(
            entity = SaveSlotEntity::class,
            parentColumns = ["id"],
            childColumns = ["saveSlotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["saveSlotId"])]
)
data class ResearchedTechEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saveSlotId: Long,
    val techId: String,
    val unlockedAtSol: Int
)

@Entity(
    tableName = "mission_logs",
    foreignKeys = [
        ForeignKey(
            entity = SaveSlotEntity::class,
            parentColumns = ["id"],
            childColumns = ["saveSlotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["saveSlotId"])]
)
data class MissionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saveSlotId: Long,
    val sol: Int,
    val severity: String,
    val message: String,
    val orderIndex: Int
)

@Entity(
    tableName = "unlocked_achievements",
    foreignKeys = [
        ForeignKey(
            entity = CommanderProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["commanderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["commanderId"]),
        Index(value = ["commanderId", "achievementId"], unique = true)
    ]
)
data class UnlockedAchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val commanderId: Long,
    val achievementId: String,
    val unlockedAt: Long
)

@Entity(
    tableName = "high_scores",
    foreignKeys = [
        ForeignKey(
            entity = CommanderProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["commanderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["commanderId"])]
)
data class HighScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val commanderId: Long,
    val commanderCallsign: String,
    val scenarioId: String,
    val stationName: String,
    val solsSurvived: Int,
    val finalCrew: Int,
    val techsUnlocked: Int,
    val score: Int,
    val isVictory: Boolean,
    val achievedAt: Long
)

data class SaveSlotWithDetails(
    @Embedded val slot: SaveSlotEntity,
    @Relation(parentColumn = "id", entityColumn = "saveSlotId")
    val modules: List<StationModuleEntity>,
    @Relation(parentColumn = "id", entityColumn = "saveSlotId")
    val techs: List<ResearchedTechEntity>,
    @Relation(parentColumn = "id", entityColumn = "saveSlotId")
    val logs: List<MissionLogEntity>
)

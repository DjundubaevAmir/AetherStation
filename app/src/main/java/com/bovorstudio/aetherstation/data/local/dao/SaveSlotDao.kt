package com.bovorstudio.aetherstation.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bovorstudio.aetherstation.data.local.entity.MissionLogEntity
import com.bovorstudio.aetherstation.data.local.entity.ResearchedTechEntity
import com.bovorstudio.aetherstation.data.local.entity.SaveSlotEntity
import com.bovorstudio.aetherstation.data.local.entity.SaveSlotWithDetails
import com.bovorstudio.aetherstation.data.local.entity.StationModuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveSlotDao {
    @Query("SELECT * FROM save_slots WHERE commanderId = :commanderId ORDER BY slotNumber ASC")
    fun observeSlotsForCommander(commanderId: Long): Flow<List<SaveSlotEntity>>

    @Transaction
    @Query("SELECT * FROM save_slots WHERE commanderId = :commanderId AND slotNumber = :slotNumber LIMIT 1")
    suspend fun getSlotWithDetails(commanderId: Long, slotNumber: Int): SaveSlotWithDetails?

    @Query("SELECT id FROM save_slots WHERE commanderId = :commanderId AND slotNumber = :slotNumber LIMIT 1")
    suspend fun findSlotId(commanderId: Long, slotNumber: Int): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlot(slot: SaveSlotEntity): Long

    @Query("DELETE FROM save_slots WHERE commanderId = :commanderId AND slotNumber = :slotNumber")
    suspend fun deleteSlot(commanderId: Long, slotNumber: Int)

    @Query("DELETE FROM station_modules WHERE saveSlotId = :saveSlotId")
    suspend fun clearModules(saveSlotId: Long)

    @Query("DELETE FROM researched_techs WHERE saveSlotId = :saveSlotId")
    suspend fun clearTechs(saveSlotId: Long)

    @Query("DELETE FROM mission_logs WHERE saveSlotId = :saveSlotId")
    suspend fun clearLogs(saveSlotId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(modules: List<StationModuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechs(techs: List<ResearchedTechEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<MissionLogEntity>)

    @Transaction
    suspend fun saveFullSlot(
        slot: SaveSlotEntity,
        modules: List<StationModuleEntity>,
        techs: List<ResearchedTechEntity>,
        logs: List<MissionLogEntity>
    ) {
        val existingId = findSlotId(slot.commanderId, slot.slotNumber)
        val targetSlotId = if (existingId != null) {
            upsertSlot(slot.copy(id = existingId))
            clearModules(existingId)
            clearTechs(existingId)
            clearLogs(existingId)
            existingId
        } else {
            upsertSlot(slot)
        }

        if (modules.isNotEmpty()) {
            insertModules(modules.map { it.copy(saveSlotId = targetSlotId) })
        }
        if (techs.isNotEmpty()) {
            insertTechs(techs.map { it.copy(saveSlotId = targetSlotId) })
        }
        if (logs.isNotEmpty()) {
            insertLogs(logs.map { it.copy(saveSlotId = targetSlotId) })
        }
    }
}

package com.bovorstudio.aetherstation.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bovorstudio.aetherstation.data.local.entity.CommanderProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CommanderDao {
    @Query("SELECT * FROM commander_profiles ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CommanderProfileEntity>>

    @Query("SELECT * FROM commander_profiles WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<CommanderProfileEntity?>

    @Query("SELECT * FROM commander_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CommanderProfileEntity?

    @Query("SELECT * FROM commander_profiles WHERE LOWER(callsign) = LOWER(:callsign) LIMIT 1")
    suspend fun getByCallsign(callsign: String): CommanderProfileEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(profile: CommanderProfileEntity): Long

    @Query(
        """
        UPDATE commander_profiles
        SET totalMissions = totalMissions + 1,
            totalVictories = totalVictories + :victoryIncrement,
            bestScore = CASE WHEN :score > bestScore THEN :score ELSE bestScore END
        WHERE id = :commanderId
        """
    )
    suspend fun recordMissionStats(commanderId: Long, victoryIncrement: Int, score: Int)
}

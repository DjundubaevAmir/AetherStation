package com.bovorstudio.aetherstation.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bovorstudio.aetherstation.data.local.entity.HighScoreEntity
import com.bovorstudio.aetherstation.data.local.entity.UnlockedAchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM high_scores ORDER BY score DESC LIMIT 50")
    fun observeTopHighScores(): Flow<List<HighScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighScore(highScore: HighScoreEntity)

    @Query("SELECT achievementId FROM unlocked_achievements WHERE commanderId = :commanderId")
    fun observeAchievementIds(commanderId: Long): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(entity: UnlockedAchievementEntity)
}

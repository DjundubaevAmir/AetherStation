package com.bovorstudio.aetherstation.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bovorstudio.aetherstation.data.local.dao.CommanderDao
import com.bovorstudio.aetherstation.data.local.dao.ProgressDao
import com.bovorstudio.aetherstation.data.local.dao.SaveSlotDao
import com.bovorstudio.aetherstation.data.local.entity.CommanderProfileEntity
import com.bovorstudio.aetherstation.data.local.entity.HighScoreEntity
import com.bovorstudio.aetherstation.data.local.entity.MissionLogEntity
import com.bovorstudio.aetherstation.data.local.entity.ResearchedTechEntity
import com.bovorstudio.aetherstation.data.local.entity.SaveSlotEntity
import com.bovorstudio.aetherstation.data.local.entity.StationModuleEntity
import com.bovorstudio.aetherstation.data.local.entity.UnlockedAchievementEntity

@Database(
    entities = [
        CommanderProfileEntity::class,
        SaveSlotEntity::class,
        StationModuleEntity::class,
        ResearchedTechEntity::class,
        MissionLogEntity::class,
        UnlockedAchievementEntity::class,
        HighScoreEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AetherDatabase : RoomDatabase() {
    abstract fun commanderDao(): CommanderDao
    abstract fun saveSlotDao(): SaveSlotDao
    abstract fun progressDao(): ProgressDao

    companion object {
        private const val DB_NAME = "aether_station.db"

        fun create(context: Context): AetherDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AetherDatabase::class.java,
                DB_NAME
            ).fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }
}

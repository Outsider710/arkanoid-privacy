package pl.nandware.arkanoid.core.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import pl.nandware.arkanoid.core.data.local.dao.*
import pl.nandware.arkanoid.core.data.local.entity.*
import pl.nandware.arkanoid.core.data.local.converter.DifficultyLevelConverter
import pl.nandware.arkanoid.core.data.local.converter.AchievementCategoryConverter

/**
 * Room database for Arkanoid game
 */
@Database(
    entities = [
        GameScoreEntity::class,
        LevelEntity::class,
        LevelProgressEntity::class,
        AchievementEntity::class,
        AchievementProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    DifficultyLevelConverter::class,
    AchievementCategoryConverter::class
)
abstract class ArkanoidDatabase : RoomDatabase() {
    
    abstract fun gameScoreDao(): GameScoreDao
    abstract fun levelDao(): LevelDao
    abstract fun levelProgressDao(): LevelProgressDao
    abstract fun achievementDao(): AchievementDao
    abstract fun achievementProgressDao(): AchievementProgressDao
    
    companion object {
        const val DATABASE_NAME = "arkanoid_database"
        
        @Volatile
        private var INSTANCE: ArkanoidDatabase? = null
        
        fun getDatabase(context: Context): ArkanoidDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ArkanoidDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

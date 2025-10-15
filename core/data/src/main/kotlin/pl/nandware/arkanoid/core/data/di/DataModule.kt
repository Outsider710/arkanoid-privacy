package pl.nandware.arkanoid.core.data.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import pl.nandware.arkanoid.core.data.local.dao.*
import pl.nandware.arkanoid.core.data.local.database.ArkanoidDatabase
import pl.nandware.arkanoid.core.data.local.datastore.GameSettingsDataStore
import pl.nandware.arkanoid.core.data.repository.GameRepositoryImpl
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Singleton

/**
 * Hilt module for data layer dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    
    @Provides
    @Singleton
    fun provideArkanoidDatabase(
        @ApplicationContext context: Context
    ): ArkanoidDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            ArkanoidDatabase::class.java,
            "arkanoid_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    
    @Provides
    fun provideGameScoreDao(database: ArkanoidDatabase): GameScoreDao {
        return database.gameScoreDao()
    }
    
    @Provides
    fun provideLevelDao(database: ArkanoidDatabase): LevelDao {
        return database.levelDao()
    }
    
    @Provides
    fun provideLevelProgressDao(database: ArkanoidDatabase): LevelProgressDao {
        return database.levelProgressDao()
    }
    
    @Provides
    fun provideAchievementDao(database: ArkanoidDatabase): AchievementDao {
        return database.achievementDao()
    }
    
    @Provides
    fun provideAchievementProgressDao(database: ArkanoidDatabase): AchievementProgressDao {
        return database.achievementProgressDao()
    }
    
    @Provides
    @Singleton
    fun provideGameSettingsDataStore(
        @ApplicationContext context: Context
    ): GameSettingsDataStore {
        return GameSettingsDataStore(context)
    }
    
    @Provides
    @Singleton
    fun provideGameRepository(
        gameScoreDao: GameScoreDao,
        levelDao: LevelDao,
        levelProgressDao: LevelProgressDao,
        gameSettingsDataStore: GameSettingsDataStore
    ): GameRepository {
        return GameRepositoryImpl(
            gameScoreDao = gameScoreDao,
            levelDao = levelDao,
            levelProgressDao = levelProgressDao,
            gameSettingsDataStore = gameSettingsDataStore
        )
    }
}
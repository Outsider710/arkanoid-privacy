package pl.nandware.arkanoid.core.data.repository

import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pl.nandware.arkanoid.core.data.local.dao.GameScoreDao
import pl.nandware.arkanoid.core.data.local.dao.LevelDao
import pl.nandware.arkanoid.core.data.local.dao.LevelProgressDao
import pl.nandware.arkanoid.core.data.local.datastore.GameSettingsDataStore
import pl.nandware.arkanoid.core.data.local.entity.GameScoreEntity
import pl.nandware.arkanoid.core.domain.model.*

class GameRepositoryImplTest {
    
    private lateinit var gameScoreDao: GameScoreDao
    private lateinit var levelDao: LevelDao
    private lateinit var levelProgressDao: LevelProgressDao
    private lateinit var gameSettingsDataStore: GameSettingsDataStore
    private lateinit var gameRepository: GameRepositoryImpl
    
    @BeforeEach
    fun setUp() {
        gameScoreDao = mockk()
        levelDao = mockk()
        levelProgressDao = mockk()
        gameSettingsDataStore = mockk()
        gameRepository = GameRepositoryImpl(
            gameScoreDao = gameScoreDao,
            levelDao = levelDao,
            levelProgressDao = levelProgressDao,
            gameSettingsDataStore = gameSettingsDataStore
        )
    }
    
    @Test
    fun `saveScore should save score to dao`() = runTest {
        // Given
        val score = GameScore(
            id = "1",
            playerId = "player1",
            score = 1000,
            level = 1,
            difficulty = DifficultyLevel.MEDIUM,
            timestamp = java.time.LocalDateTime.now(),
            isLocal = true
        )
        
        coEvery { gameScoreDao.insertScore(any()) } returns Unit
        
        // When
        gameRepository.saveScore(score)
        
        // Then
        coVerify { gameScoreDao.insertScore(any()) }
    }
    
    @Test
    fun `getLocalScores should return scores from dao`() = runTest {
        // Given
        val scoreEntities = listOf(
            GameScoreEntity(
                id = "1",
                playerId = "player1",
                score = 1000,
                level = 1,
                difficulty = DifficultyLevel.MEDIUM,
                timestamp = System.currentTimeMillis(),
                isLocal = true
            )
        )
        
        coEvery { gameScoreDao.getLocalScores(10) } returns flowOf(scoreEntities)
        
        // When
        val result = gameRepository.getLocalScores(10)
        
        // Then
        result.collect { scores ->
            assertEquals(1, scores.size)
            assertEquals("1", scores[0].id)
            assertEquals("player1", scores[0].playerId)
            assertEquals(1000, scores[0].score)
        }
    }
    
    @Test
    fun `getGameSettings should return settings from dataStore`() = runTest {
        // Given
        val expectedSettings = GameSettings(
            audioEnabled = true,
            musicVolume = 0.7f,
            soundEffectsVolume = 0.8f,
            hapticFeedbackEnabled = true,
            controlScheme = ControlScheme.TOUCH,
            difficulty = DifficultyLevel.MEDIUM,
            theme = "retro",
            language = "en",
            showFPS = false,
            autoSave = true
        )
        
        coEvery { gameSettingsDataStore.gameSettings } returns flowOf(expectedSettings)
        
        // When
        val result = gameRepository.getGameSettings()
        
        // Then
        result.collect { settings ->
            assertEquals(expectedSettings, settings)
        }
    }
    
    @Test
    fun `saveGameSettings should save settings to dataStore`() = runTest {
        // Given
        val settings = GameSettings()
        coEvery { gameSettingsDataStore.saveGameSettings(any()) } returns Unit
        
        // When
        gameRepository.saveGameSettings(settings)
        
        // Then
        coVerify { gameSettingsDataStore.saveGameSettings(settings) }
    }
}

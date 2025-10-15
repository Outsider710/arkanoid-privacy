package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.*

/**
 * Repository for game-related data operations
 */
interface GameRepository {
    
    // Game State
    suspend fun saveGameState(gameState: GameState)
    suspend fun getGameState(): Flow<GameState>
    
    // Scores
    suspend fun saveScore(score: GameScore)
    suspend fun getLocalScores(limit: Int = 10): Flow<List<GameScore>>
    suspend fun getHighScores(limit: Int = 10): Flow<List<HighScore>>
    suspend fun getPlayerStats(playerId: String): Flow<PlayerStats>
    
    // Levels
    suspend fun getLevel(levelId: String): Level?
    suspend fun getAllLevels(): Flow<List<Level>>
    suspend fun getLevelsByDifficulty(difficulty: DifficultyLevel): Flow<List<Level>>
    suspend fun saveLevel(level: Level)
    suspend fun generateRandomLevel(difficulty: DifficultyLevel): Level
    
    // Progress
    suspend fun saveLevelProgress(levelId: String, completed: Boolean, score: Int)
    suspend fun getLevelProgress(levelId: String): Flow<LevelProgress>
    suspend fun getUnlockedLevels(): Flow<List<String>>
    
    // Settings
    suspend fun saveGameSettings(settings: GameSettings)
    suspend fun getGameSettings(): Flow<GameSettings>
    
    suspend fun saveAudioSettings(settings: AudioSettings)
    suspend fun getAudioSettings(): Flow<AudioSettings>
    
    suspend fun saveInputSettings(settings: InputSettings)
    suspend fun getInputSettings(): Flow<InputSettings>
}

/**
 * Represents level progress
 */
data class LevelProgress(
    val levelId: String,
    val isCompleted: Boolean = false,
    val bestScore: Int = 0,
    val attempts: Int = 0,
    val stars: Int = 0, // 1-3 stars based on performance
    val completedAt: Long? = null
)

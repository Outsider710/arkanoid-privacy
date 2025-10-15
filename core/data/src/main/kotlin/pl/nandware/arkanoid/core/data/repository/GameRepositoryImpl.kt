package pl.nandware.arkanoid.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.nandware.arkanoid.core.data.local.dao.*
import pl.nandware.arkanoid.core.data.local.datastore.GameSettingsDataStore
import pl.nandware.arkanoid.core.data.mapper.GameScoreMapper
import pl.nandware.arkanoid.core.data.mapper.LevelMapper
import pl.nandware.arkanoid.core.domain.model.*
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of GameRepository
 */
@Singleton
class GameRepositoryImpl @Inject constructor(
    private val gameScoreDao: GameScoreDao,
    private val levelDao: LevelDao,
    private val levelProgressDao: LevelProgressDao,
    private val gameSettingsDataStore: GameSettingsDataStore
) : GameRepository {
    
    override suspend fun saveGameState(gameState: GameState) {
        // TODO: Implement game state saving
    }
    
    override fun getGameState(): Flow<GameState> {
        // TODO: Implement game state retrieval
        return kotlinx.coroutines.flow.flowOf(GameState.MENU)
    }
    
    override suspend fun saveScore(score: GameScore) {
        val entity = GameScoreMapper.toEntity(score)
        gameScoreDao.insertScore(entity)
    }
    
    override fun getLocalScores(limit: Int): Flow<List<GameScore>> {
        return gameScoreDao.getLocalScores(limit).map { entities ->
            GameScoreMapper.toDomainList(entities)
        }
    }
    
    override fun getHighScores(limit: Int): Flow<List<HighScore>> {
        return gameScoreDao.getLocalScores(limit).map { entities ->
            entities.map { entity ->
                HighScore(
                    id = entity.id,
                    playerName = "Player ${entity.playerId}", // TODO: Get actual player name
                    score = entity.score,
                    level = entity.level,
                    difficulty = entity.difficulty,
                    timestamp = java.time.LocalDateTime.ofEpochSecond(entity.timestamp, 0, java.time.ZoneOffset.UTC),
                    rank = 0 // TODO: Calculate rank
                )
            }
        }
    }
    
    override fun getPlayerStats(playerId: String): Flow<PlayerStats> {
        return gameScoreDao.getPlayerScores(playerId).map { scores ->
            val totalScore = scores.sumOf { it.score.toLong() }
            val gamesPlayed = scores.size
            val highestLevel = scores.maxOfOrNull { it.level } ?: 0
            val averageScore = if (gamesPlayed > 0) totalScore.toDouble() / gamesPlayed else 0.0
            
            PlayerStats(
                playerId = playerId,
                totalScore = totalScore,
                gamesPlayed = gamesPlayed,
                highestLevel = highestLevel,
                averageScore = averageScore,
                totalPlayTime = 0, // TODO: Calculate play time
                achievementsUnlocked = 0 // TODO: Get from achievements
            )
        }
    }
    
    override suspend fun getLevel(levelId: String): Level? {
        val entity = levelDao.getLevel(levelId)
        return entity?.let { LevelMapper.toDomain(it) }
    }
    
    override fun getAllLevels(): Flow<List<Level>> {
        return levelDao.getAllLevels().map { entities ->
            LevelMapper.toDomainList(entities)
        }
    }
    
    override fun getLevelsByDifficulty(difficulty: DifficultyLevel): Flow<List<Level>> {
        return levelDao.getLevelsByDifficulty(difficulty).map { entities ->
            LevelMapper.toDomainList(entities)
        }
    }
    
    override suspend fun saveLevel(level: Level) {
        val entity = LevelMapper.toEntity(level)
        levelDao.insertLevel(entity)
    }
    
    override suspend fun generateRandomLevel(difficulty: DifficultyLevel): Level {
        // TODO: Implement random level generation
        return Level(
            id = "random_${System.currentTimeMillis()}",
            name = "Random Level",
            difficulty = difficulty,
            targetScore = when (difficulty) {
                DifficultyLevel.EASY -> 1000
                DifficultyLevel.MEDIUM -> 2000
                DifficultyLevel.HARD -> 3000
                DifficultyLevel.EXPERT -> 5000
            },
            bricks = emptyList() // TODO: Generate random bricks
        )
    }
    
    override suspend fun saveLevelProgress(levelId: String, completed: Boolean, score: Int) {
        val progress = LevelProgressEntity(
            levelId = levelId,
            isCompleted = completed,
            bestScore = score,
            attempts = 1, // TODO: Increment attempts
            stars = when {
                score >= 1000 -> 3
                score >= 500 -> 2
                score >= 100 -> 1
                else -> 0
            },
            completedAt = if (completed) System.currentTimeMillis() else null
        )
        levelProgressDao.insertLevelProgress(progress)
    }
    
    override fun getLevelProgress(levelId: String): Flow<LevelProgress> {
        return levelProgressDao.getLevelProgress(levelId).map { entity ->
            LevelProgress(
                levelId = levelId,
                isCompleted = entity?.isCompleted ?: false,
                bestScore = entity?.bestScore ?: 0,
                attempts = entity?.attempts ?: 0,
                stars = entity?.stars ?: 0,
                completedAt = entity?.completedAt
            )
        }
    }
    
    override fun getUnlockedLevels(): Flow<List<String>> {
        return levelProgressDao.getUnlockedLevels()
    }
    
    override fun getGameSettings(): Flow<GameSettings> {
        return gameSettingsDataStore.gameSettings
    }
    
    override suspend fun saveGameSettings(settings: GameSettings) {
        gameSettingsDataStore.saveGameSettings(settings)
    }
    
    override fun getAudioSettings(): Flow<AudioSettings> {
        return gameSettingsDataStore.audioSettings
    }
    
    override suspend fun saveAudioSettings(settings: AudioSettings) {
        gameSettingsDataStore.saveAudioSettings(settings)
    }
    
    override fun getInputSettings(): Flow<InputSettings> {
        return gameSettingsDataStore.inputSettings
    }
    
    override suspend fun saveInputSettings(settings: InputSettings) {
        gameSettingsDataStore.saveInputSettings(settings)
    }
}

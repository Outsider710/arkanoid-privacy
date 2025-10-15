package pl.nandware.arkanoid.core.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.data.local.entity.GameScoreEntity
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel

/**
 * DAO for game scores
 */
@Dao
interface GameScoreDao {
    
    @Query("SELECT * FROM game_scores ORDER BY score DESC LIMIT :limit")
    fun getLocalScores(limit: Int = 10): Flow<List<GameScoreEntity>>
    
    @Query("SELECT * FROM game_scores WHERE playerId = :playerId ORDER BY score DESC")
    fun getPlayerScores(playerId: String): Flow<List<GameScoreEntity>>
    
    @Query("SELECT * FROM game_scores WHERE difficulty = :difficulty ORDER BY score DESC LIMIT :limit")
    fun getScoresByDifficulty(difficulty: DifficultyLevel, limit: Int = 10): Flow<List<GameScoreEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: GameScoreEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScores(scores: List<GameScoreEntity>)
    
    @Delete
    suspend fun deleteScore(score: GameScoreEntity)
    
    @Query("DELETE FROM game_scores WHERE playerId = :playerId")
    suspend fun deletePlayerScores(playerId: String)
    
    @Query("SELECT COUNT(*) FROM game_scores WHERE playerId = :playerId")
    suspend fun getPlayerScoreCount(playerId: String): Int
    
    @Query("SELECT AVG(score) FROM game_scores WHERE playerId = :playerId")
    suspend fun getPlayerAverageScore(playerId: String): Double?
    
    @Query("SELECT MAX(score) FROM game_scores WHERE playerId = :playerId")
    suspend fun getPlayerHighestScore(playerId: String): Int?
}

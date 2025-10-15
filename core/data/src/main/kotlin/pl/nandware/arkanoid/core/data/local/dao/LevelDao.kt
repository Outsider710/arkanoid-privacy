package pl.nandware.arkanoid.core.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.data.local.entity.LevelEntity
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel

/**
 * DAO for game levels
 */
@Dao
interface LevelDao {
    
    @Query("SELECT * FROM levels WHERE id = :levelId")
    suspend fun getLevel(levelId: String): LevelEntity?
    
    @Query("SELECT * FROM levels ORDER BY difficulty, name")
    fun getAllLevels(): Flow<List<LevelEntity>>
    
    @Query("SELECT * FROM levels WHERE difficulty = :difficulty ORDER BY name")
    fun getLevelsByDifficulty(difficulty: DifficultyLevel): Flow<List<LevelEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevel(level: LevelEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevels(levels: List<LevelEntity>)
    
    @Update
    suspend fun updateLevel(level: LevelEntity)
    
    @Delete
    suspend fun deleteLevel(level: LevelEntity)
    
    @Query("DELETE FROM levels")
    suspend fun deleteAllLevels()
    
    @Query("SELECT COUNT(*) FROM levels")
    suspend fun getLevelCount(): Int
    
    @Query("SELECT COUNT(*) FROM levels WHERE difficulty = :difficulty")
    suspend fun getLevelCountByDifficulty(difficulty: DifficultyLevel): Int
}

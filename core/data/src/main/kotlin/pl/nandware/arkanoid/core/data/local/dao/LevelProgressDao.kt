package pl.nandware.arkanoid.core.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.data.local.entity.LevelProgressEntity

/**
 * DAO for level progress
 */
@Dao
interface LevelProgressDao {
    
    @Query("SELECT * FROM level_progress WHERE levelId = :levelId")
    fun getLevelProgress(levelId: String): Flow<LevelProgressEntity?>
    
    @Query("SELECT * FROM level_progress WHERE isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedLevels(): Flow<List<LevelProgressEntity>>
    
    @Query("SELECT levelId FROM level_progress WHERE isCompleted = 1")
    fun getUnlockedLevels(): Flow<List<String>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLevelProgress(progress: LevelProgressEntity)
    
    @Update
    suspend fun updateLevelProgress(progress: LevelProgressEntity)
    
    @Delete
    suspend fun deleteLevelProgress(progress: LevelProgressEntity)
    
    @Query("DELETE FROM level_progress WHERE levelId = :levelId")
    suspend fun deleteLevelProgress(levelId: String)
    
    @Query("SELECT COUNT(*) FROM level_progress WHERE isCompleted = 1")
    suspend fun getCompletedLevelsCount(): Int
    
    @Query("SELECT AVG(stars) FROM level_progress WHERE isCompleted = 1")
    suspend fun getAverageStars(): Double?
}

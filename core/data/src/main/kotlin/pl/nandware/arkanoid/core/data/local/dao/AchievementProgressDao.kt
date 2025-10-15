package pl.nandware.arkanoid.core.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.data.local.entity.AchievementProgressEntity

/**
 * DAO for achievement progress
 */
@Dao
interface AchievementProgressDao {
    
    @Query("SELECT * FROM achievement_progress WHERE playerId = :playerId ORDER BY isUnlocked DESC, progress DESC")
    fun getPlayerAchievements(playerId: String): Flow<List<AchievementProgressEntity>>
    
    @Query("SELECT * FROM achievement_progress WHERE playerId = :playerId AND achievementId = :achievementId")
    fun getAchievementProgress(playerId: String, achievementId: String): Flow<AchievementProgressEntity?>
    
    @Query("SELECT * FROM achievement_progress WHERE playerId = :playerId AND isUnlocked = 1")
    fun getUnlockedAchievements(playerId: String): Flow<List<AchievementProgressEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievementProgress(progress: AchievementProgressEntity)
    
    @Update
    suspend fun updateAchievementProgress(progress: AchievementProgressEntity)
    
    @Delete
    suspend fun deleteAchievementProgress(progress: AchievementProgressEntity)
    
    @Query("DELETE FROM achievement_progress WHERE playerId = :playerId")
    suspend fun deletePlayerAchievements(playerId: String)
    
    @Query("SELECT COUNT(*) FROM achievement_progress WHERE playerId = :playerId AND isUnlocked = 1")
    suspend fun getUnlockedAchievementsCount(playerId: String): Int
    
    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getTotalAchievementsCount(): Int
}

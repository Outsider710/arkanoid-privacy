package pl.nandware.arkanoid.core.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.data.local.entity.AchievementEntity
import pl.nandware.arkanoid.core.domain.model.AchievementCategory

/**
 * DAO for achievements
 */
@Dao
interface AchievementDao {
    
    @Query("SELECT * FROM achievements ORDER BY category, points DESC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>
    
    @Query("SELECT * FROM achievements WHERE id = :achievementId")
    suspend fun getAchievement(achievementId: String): AchievementEntity?
    
    @Query("SELECT * FROM achievements WHERE category = :category ORDER BY points DESC")
    fun getAchievementsByCategory(category: AchievementCategory): Flow<List<AchievementEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)
    
    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)
    
    @Delete
    suspend fun deleteAchievement(achievement: AchievementEntity)
    
    @Query("DELETE FROM achievements")
    suspend fun deleteAllAchievements()
    
    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getAchievementCount(): Int
}

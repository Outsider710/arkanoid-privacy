package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.Achievement
import pl.nandware.arkanoid.core.domain.model.AchievementProgress

/**
 * Repository for achievement-related data operations
 */
interface AchievementRepository {
    
    // Achievements
    suspend fun getAllAchievements(): Flow<List<Achievement>>
    suspend fun getAchievement(achievementId: String): Achievement?
    suspend fun getAchievementsByCategory(category: pl.nandware.arkanoid.core.domain.model.AchievementCategory): Flow<List<Achievement>>
    
    // Progress
    suspend fun getPlayerAchievements(playerId: String): Flow<List<AchievementProgress>>
    suspend fun getAchievementProgress(playerId: String, achievementId: String): Flow<AchievementProgress?>
    suspend fun updateAchievementProgress(progress: AchievementProgress)
    suspend fun unlockAchievement(playerId: String, achievementId: String)
    
    // Statistics
    suspend fun getUnlockedAchievementsCount(playerId: String): Flow<Int>
    suspend fun getTotalAchievementsCount(): Flow<Int>
    suspend fun getAchievementCompletionPercentage(playerId: String): Flow<Float>
}

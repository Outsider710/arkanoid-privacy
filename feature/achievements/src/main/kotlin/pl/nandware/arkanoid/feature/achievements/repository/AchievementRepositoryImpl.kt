package pl.nandware.arkanoid.feature.achievements.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.nandware.arkanoid.core.data.local.dao.AchievementDao
import pl.nandware.arkanoid.core.data.local.dao.AchievementProgressDao
import pl.nandware.arkanoid.core.data.local.entity.AchievementEntity
import pl.nandware.arkanoid.core.data.local.entity.AchievementProgressEntity
import pl.nandware.arkanoid.core.domain.model.Achievement
import pl.nandware.arkanoid.core.domain.model.AchievementCategory
import pl.nandware.arkanoid.core.domain.model.AchievementProgress
import pl.nandware.arkanoid.core.domain.repository.AchievementRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AchievementRepository
 */
@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao,
    private val achievementProgressDao: AchievementProgressDao
) : AchievementRepository {
    
    override suspend fun getAllAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getAchievement(achievementId: String): Achievement? {
        val entity = achievementDao.getAchievement(achievementId)
        return entity?.toDomain()
    }
    
    override suspend fun getAchievementsByCategory(category: AchievementCategory): Flow<List<Achievement>> {
        return achievementDao.getAchievementsByCategory(category).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getPlayerAchievements(playerId: String): Flow<List<AchievementProgress>> {
        return achievementProgressDao.getPlayerAchievements(playerId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getAchievementProgress(playerId: String, achievementId: String): Flow<AchievementProgress?> {
        return achievementProgressDao.getAchievementProgress(playerId, achievementId).map { entity ->
            entity?.toDomain()
        }
    }
    
    override suspend fun updateAchievementProgress(progress: AchievementProgress) {
        val entity = progress.toEntity()
        achievementProgressDao.insertAchievementProgress(entity)
    }
    
    override suspend fun unlockAchievement(playerId: String, achievementId: String) {
        val progress = AchievementProgress(
            achievementId = achievementId,
            playerId = playerId,
            isUnlocked = true,
            progress = 1.0f,
            unlockedAt = java.time.LocalDateTime.now(),
            currentValue = 1,
            targetValue = 1
        )
        updateAchievementProgress(progress)
    }
    
    override suspend fun getUnlockedAchievementsCount(playerId: String): Flow<Int> {
        return achievementProgressDao.getUnlockedAchievements(playerId).map { it.size }
    }
    
    override suspend fun getTotalAchievementsCount(): Flow<Int> {
        return achievementDao.getAllAchievements().map { it.size }
    }
    
    override suspend fun getAchievementCompletionPercentage(playerId: String): Flow<Float> {
        return kotlinx.coroutines.flow.combine(
            getUnlockedAchievementsCount(playerId),
            getTotalAchievementsCount()
        ) { unlocked, total ->
            if (total > 0) unlocked.toFloat() / total.toFloat() else 0f
        }
    }
}

// Extension functions for mapping between domain and data models
private fun AchievementEntity.toDomain(): Achievement {
    return Achievement(
        id = id,
        name = name,
        description = description,
        icon = icon,
        category = category,
        points = points,
        isSecret = isSecret,
        requirements = emptyMap() // TODO: Parse requirements from JSON
    )
}

private fun AchievementProgressEntity.toDomain(): AchievementProgress {
    return AchievementProgress(
        achievementId = achievementId,
        playerId = playerId,
        isUnlocked = isUnlocked,
        progress = progress,
        unlockedAt = unlockedAt?.let { 
            java.time.LocalDateTime.ofEpochSecond(it, 0, java.time.ZoneOffset.UTC)
        },
        currentValue = currentValue,
        targetValue = targetValue
    )
}

private fun AchievementProgress.toEntity(): AchievementProgressEntity {
    return AchievementProgressEntity(
        id = "${achievementId}_${playerId}",
        achievementId = achievementId,
        playerId = playerId,
        isUnlocked = isUnlocked,
        progress = progress,
        unlockedAt = unlockedAt?.toEpochSecond(java.time.ZoneOffset.UTC),
        currentValue = currentValue,
        targetValue = targetValue
    )
}

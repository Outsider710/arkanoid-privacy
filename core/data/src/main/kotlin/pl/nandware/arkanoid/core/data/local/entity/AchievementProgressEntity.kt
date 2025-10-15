package pl.nandware.arkanoid.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for achievement progress
 */
@Entity(tableName = "achievement_progress")
data class AchievementProgressEntity(
    @PrimaryKey
    val id: String, // combination of achievementId + playerId
    val achievementId: String,
    val playerId: String,
    val isUnlocked: Boolean = false,
    val progress: Float = 0.0f,
    val unlockedAt: Long? = null,
    val currentValue: Int = 0,
    val targetValue: Int = 1
)

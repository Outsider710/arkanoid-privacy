package pl.nandware.arkanoid.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for level progress
 */
@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey
    val levelId: String,
    val isCompleted: Boolean = false,
    val bestScore: Int = 0,
    val attempts: Int = 0,
    val stars: Int = 0,
    val completedAt: Long? = null
)

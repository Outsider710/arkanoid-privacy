package pl.nandware.arkanoid.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import pl.nandware.arkanoid.core.domain.model.AchievementCategory

/**
 * Room entity for achievements
 */
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val category: AchievementCategory,
    val points: Int,
    val isSecret: Boolean = false,
    val requirementsJson: String // JSON string of requirements
)

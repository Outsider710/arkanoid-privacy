package pl.nandware.arkanoid.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel

/**
 * Room entity for game levels
 */
@Entity(tableName = "levels")
data class LevelEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val difficulty: DifficultyLevel,
    val targetScore: Int,
    val timeLimit: Int?,
    val bricksJson: String, // JSON string of bricks
    val powerUpsJson: String, // JSON string of power-ups
    val background: String = "default",
    val music: String = "default"
)

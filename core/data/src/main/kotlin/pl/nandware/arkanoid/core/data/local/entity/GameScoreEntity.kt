package pl.nandware.arkanoid.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel

/**
 * Room entity for game scores
 */
@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey
    val id: String,
    val playerId: String,
    val score: Int,
    val level: Int,
    val difficulty: DifficultyLevel,
    val timestamp: Long,
    val isLocal: Boolean = true
)

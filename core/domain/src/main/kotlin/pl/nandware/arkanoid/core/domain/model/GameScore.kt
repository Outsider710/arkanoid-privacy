package pl.nandware.arkanoid.core.domain.model

import java.time.LocalDateTime

/**
 * Represents a game score with metadata
 */
data class GameScore(
    val id: String = "",
    val playerId: String,
    val score: Int,
    val level: Int,
    val difficulty: DifficultyLevel,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val isLocal: Boolean = true
)

/**
 * Represents a high score entry
 */
data class HighScore(
    val id: String = "",
    val playerName: String,
    val score: Int,
    val level: Int,
    val difficulty: DifficultyLevel,
    val timestamp: LocalDateTime,
    val rank: Int = 0
)

/**
 * Represents player statistics
 */
data class PlayerStats(
    val playerId: String,
    val totalScore: Long = 0,
    val gamesPlayed: Int = 0,
    val highestLevel: Int = 0,
    val averageScore: Double = 0.0,
    val totalPlayTime: Long = 0, // in minutes
    val achievementsUnlocked: Int = 0
)
package pl.nandware.arkanoid.core.domain.model

import java.time.LocalDateTime

/**
 * Represents a game achievement
 */
data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val category: AchievementCategory,
    val points: Int,
    val isSecret: Boolean = false,
    val requirements: Map<String, Any> = emptyMap()
)

/**
 * Represents a player's achievement progress
 */
data class AchievementProgress(
    val achievementId: String,
    val playerId: String,
    val isUnlocked: Boolean = false,
    val progress: Float = 0.0f, // 0.0 to 1.0
    val unlockedAt: LocalDateTime? = null,
    val currentValue: Int = 0,
    val targetValue: Int = 1
)

/**
 * Categories of achievements
 */
enum class AchievementCategory {
    SCORING,        // Score-related achievements
    LEVELS,         // Level completion achievements
    COMBOS,         // Combo-related achievements
    SPECIAL,        // Special gameplay achievements
    COLLECTION,     // Collection achievements
    SECRET          // Secret achievements
}

/**
 * Represents achievement requirements
 */
data class AchievementRequirement(
    val type: RequirementType,
    val value: Int,
    val description: String
)

/**
 * Types of achievement requirements
 */
enum class RequirementType {
    SCORE,              // Reach a certain score
    LEVELS_COMPLETED,   // Complete certain number of levels
    CONSECUTIVE_HITS,   // Hit bricks consecutively
    POWER_UPS_USED,     // Use certain number of power-ups
    GAMES_PLAYED,       // Play certain number of games
    TIME_PLAYED,        // Play for certain amount of time
    COMBO_COUNT,        // Achieve certain combo count
    PERFECT_LEVEL       // Complete level without losing life
}

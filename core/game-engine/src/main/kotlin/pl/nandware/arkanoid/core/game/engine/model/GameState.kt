package pl.nandware.arkanoid.core.game.engine.model

import pl.nandware.arkanoid.core.domain.model.DifficultyLevel

/**
 * Game state for the physics engine
 */
data class GameState(
    val level: Int = 1,
    val score: Int = 0,
    val lives: Int = 3,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isLevelComplete: Boolean = false,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val timeRemaining: Int? = null, // in milliseconds
    val powerUps: List<PowerUp> = emptyList(),
    val activePowerUps: Map<PowerUpType, Int> = emptyMap() // PowerUpType -> time remaining
)

/**
 * Game physics configuration
 */
data class PhysicsConfig(
    val gravity: Float = 0f, // No gravity in Arkanoid
    val friction: Float = 0.98f, // Air resistance
    val ballSpeed: Float = 300f,
    val ballSpeedMultiplier: Float = 1.1f, // Speed increase per level
    val paddleSpeed: Float = 400f,
    val powerUpFallSpeed: Float = 50f,
    val laserSpeed: Float = 800f,
    val collisionDamping: Float = 0.8f, // Energy loss on collision
    val minBallAngle: Float = 0.2f, // Minimum angle to prevent horizontal bouncing
    val maxBallAngle: Float = 1.4f // Maximum angle (80 degrees)
)

/**
 * Game level configuration
 */
data class LevelConfig(
    val level: Int,
    val difficulty: DifficultyLevel,
    val targetScore: Int,
    val timeLimit: Int? = null,
    val ballSpeed: Float,
    val paddleSpeed: Float,
    val brickRows: Int,
    val brickColumns: Int,
    val powerUpChance: Float,
    val specialBrickChance: Float
)

/**
 * Collision result
 */
data class CollisionResult(
    val type: CollisionType,
    val object1: GameObject,
    val object2: GameObject? = null,
    val points: Int = 0,
    val powerUp: PowerUp? = null,
    val shouldBounce: Boolean = true
)

/**
 * Types of collisions
 */
enum class CollisionType {
    BALL_PADDLE,
    BALL_BRICK,
    BALL_WALL,
    PADDLE_POWERUP,
    BALL_POWERUP,
    LASER_BRICK,
    BALL_BOTTOM // Ball hit bottom of screen
}

/**
 * Game event
 */
sealed class GameEvent {
    data class BrickDestroyed(val brick: Brick, val points: Int) : GameEvent()
    data class PowerUpCollected(val powerUp: PowerUp) : GameEvent()
    data class PowerUpExpired(val powerUpType: PowerUpType) : GameEvent()
    data class ComboIncreased(val combo: Int) : GameEvent()
    data class ComboReset : GameEvent()
    data class LifeLost : GameEvent()
    data class LevelComplete : GameEvent()
    data class GameOver : GameEvent()
    data class ScoreChanged(val newScore: Int) : GameEvent()
    data class LivesChanged(val newLives: Int) : GameEvent()
}

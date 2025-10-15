package pl.nandware.arkanoid.core.domain.model

/**
 * Represents a game level
 */
data class Level(
    val id: String,
    val name: String,
    val difficulty: DifficultyLevel,
    val targetScore: Int,
    val timeLimit: Int? = null, // in seconds, null = no time limit
    val bricks: List<BrickData>,
    val powerUps: List<PowerUpData> = emptyList(),
    val background: String = "default",
    val music: String = "default"
)

/**
 * Represents brick data for a level
 */
data class BrickData(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: BrickType,
    val points: Int = 10,
    val powerUpChance: Float = 0.1f
)

/**
 * Represents power-up data for a level
 */
data class PowerUpData(
    val x: Float,
    val y: Float,
    val type: PowerUpType,
    val duration: Int = 10 // in seconds
)

/**
 * Types of bricks in the game
 */
enum class BrickType {
    NORMAL,         // 1 hit to destroy
    STRONG,         // 2 hits to destroy
    UNBREAKABLE,    // Cannot be destroyed
    BONUS,          // Extra points
    EXPLOSIVE       // Destroys nearby bricks
}

/**
 * Types of power-ups in the game
 */
enum class PowerUpType {
    EXTRA_LIFE,         // Extra life
    ENLARGE_PADDLE,     // Bigger paddle
    SHRINK_PADDLE,      // Smaller paddle
    MULTI_BALL,         // Multiple balls
    LASER_PADDLE,       // Paddle shoots lasers
    STICKY_PADDLE,      // Ball sticks to paddle
    SLOW_BALL,          // Slower ball
    FAST_BALL,          // Faster ball
    EXTRA_POINTS,       // 2x points
    SHIELD              // Ball protection
}

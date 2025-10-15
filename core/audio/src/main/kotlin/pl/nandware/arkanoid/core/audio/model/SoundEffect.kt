package pl.nandware.arkanoid.core.audio.model

/**
 * Represents a sound effect
 */
data class SoundEffect(
    val id: String,
    val name: String,
    val filePath: String,
    val volume: Float = 1.0f,
    val priority: Int = 0, // Higher number = higher priority
    val maxInstances: Int = 1, // Maximum number of simultaneous instances
    val category: SoundEffectCategory
)

/**
 * Categories of sound effects
 */
enum class SoundEffectCategory {
    GAME,           // Game-related sounds (ball hit, brick break, etc.)
    UI,             // UI sounds (button click, menu navigation)
    POWER_UP,       // Power-up sounds
    ACHIEVEMENT,    // Achievement sounds
    NOTIFICATION    // Notification sounds
}

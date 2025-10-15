package pl.nandware.arkanoid.core.audio.model

/**
 * Represents an audio track
 */
data class AudioTrack(
    val id: String,
    val name: String,
    val filePath: String,
    val duration: Long, // in milliseconds
    val volume: Float = 1.0f,
    val isLooping: Boolean = false,
    val category: AudioCategory
)

/**
 * Categories of audio tracks
 */
enum class AudioCategory {
    MUSIC,          // Background music
    SOUND_EFFECT,   // Sound effects
    UI_SOUND,       // UI sounds
    AMBIENT         // Ambient sounds
}

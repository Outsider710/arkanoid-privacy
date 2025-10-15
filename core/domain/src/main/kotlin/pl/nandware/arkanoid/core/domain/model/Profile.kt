package pl.nandware.arkanoid.core.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String = "", // to samo co auth uid
    val username: String = "",
    val displayName: String? = null,
    val photoUrl: String? = null,
    val settings: UserSettings = UserSettings(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis(),
)

@Serializable
data class UserSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val difficulty: GameDifficulty = GameDifficulty.MEDIUM,
    val language: String? = null,
)

@Serializable
enum class GameDifficulty {
    EASY,
    MEDIUM,
    HARD
}

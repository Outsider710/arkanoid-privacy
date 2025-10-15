package pl.nandware.arkanoid.core.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class GameScore(
    val id: String = "",
    val userId: String = "",
    val score: Int = 0,
    val level: Int = 1,
    val timePlayed: Long = 0L, // w milisekundach
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class RankingEntry(
    val user: User = User(),
    val score: GameScore = GameScore(),
    val position: Int = 0,
)

package pl.nandware.arkanoid.core.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class GameState(
    val score: Int = 0,
    val level: Int = 1,
    val lives: Int = 3,
    val isGameOver: Boolean = false,
    val isPaused: Boolean = false,
    val isGameWon: Boolean = false,
)

@Serializable
data class Ball(
    val x: Float,
    val y: Float,
    val velocityX: Float,
    val velocityY: Float,
    val radius: Float = 10f,
)

@Serializable
data class Paddle(
    val x: Float,
    val y: Float,
    val width: Float = 100f,
    val height: Float = 20f,
)

@Serializable
data class Brick(
    val x: Float,
    val y: Float,
    val width: Float = 60f,
    val height: Float = 20f,
    val isDestroyed: Boolean = false,
    val points: Int = 10,
)

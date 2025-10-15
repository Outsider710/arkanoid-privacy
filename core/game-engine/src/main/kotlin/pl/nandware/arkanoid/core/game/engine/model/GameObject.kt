package pl.nandware.arkanoid.core.game.engine.model

import pl.nandware.arkanoid.core.domain.model.BrickType
import pl.nandware.arkanoid.core.domain.model.PowerUpType

/**
 * Base class for all game objects
 */
abstract class GameObject(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float,
    var velocityX: Float = 0f,
    var velocityY: Float = 0f,
    var isActive: Boolean = true
) {
    fun update(deltaTime: Float) {
        if (isActive) {
            x += velocityX * deltaTime
            y += velocityY * deltaTime
        }
    }
    
    fun intersects(other: GameObject): Boolean {
        return x < other.x + other.width &&
                x + width > other.x &&
                y < other.y + other.height &&
                y + height > other.y
    }
    
    fun getCenterX(): Float = x + width / 2
    fun getCenterY(): Float = y + height / 2
}

/**
 * Ball game object
 */
class Ball(
    x: Float,
    y: Float,
    var radius: Float,
    var speed: Float = 300f,
    var isFast: Boolean = false,
    var isSlow: Boolean = false,
    var hasShield: Boolean = false
) : GameObject(x - radius, y - radius, radius * 2, radius * 2) {
    
    fun setVelocity(angle: Float) {
        val currentSpeed = when {
            isFast -> speed * 1.5f
            isSlow -> speed * 0.7f
            else -> speed
        }
        velocityX = kotlin.math.cos(angle) * currentSpeed
        velocityY = kotlin.math.sin(angle) * currentSpeed
    }
    
    fun bounceX() {
        velocityX = -velocityX
    }
    
    fun bounceY() {
        velocityY = -velocityY
    }
    
    fun bounceOffPaddle(paddleX: Float, paddleWidth: Float) {
        val relativeIntersectX = (getCenterX() - (paddleX + paddleWidth / 2)) / (paddleWidth / 2)
        val bounceAngle = relativeIntersectX * (Math.PI / 3) // Max 60 degrees
        setVelocity(bounceAngle.toFloat())
    }
}

/**
 * Paddle game object
 */
class Paddle(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    var speed: Float = 400f,
    var isEnlarged: Boolean = false,
    var isShrunk: Boolean = false,
    var hasLaser: Boolean = false,
    var isSticky: Boolean = false
) : GameObject(x, y, width, height) {
    
    fun moveLeft(deltaTime: Float, screenWidth: Float) {
        val newX = x - speed * deltaTime
        x = kotlin.math.max(0f, newX)
    }
    
    fun moveRight(deltaTime: Float, screenWidth: Float) {
        val newX = x + speed * deltaTime
        x = kotlin.math.min(screenWidth - width, newX)
    }
    
    fun getEffectiveWidth(): Float {
        return when {
            isEnlarged -> width * 1.5f
            isShrunk -> width * 0.7f
            else -> width
        }
    }
}

/**
 * Brick game object
 */
class Brick(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    val type: BrickType,
    val points: Int = 10,
    val powerUpChance: Float = 0.1f,
    var hitsRequired: Int = 1,
    var currentHits: Int = 0
) : GameObject(x, y, width, height) {
    
    val isDestroyed: Boolean
        get() = currentHits >= hitsRequired
    
    val isHit: Boolean
        get() = currentHits > 0
    
    fun hit(): Boolean {
        if (type == BrickType.UNBREAKABLE) return false
        currentHits++
        return isDestroyed
    }
    
    fun getHitsRemaining(): Int = hitsRequired - currentHits
}

/**
 * Power-up game object
 */
class PowerUp(
    x: Float,
    y: Float,
    val type: PowerUpType,
    val duration: Int = 10000, // 10 seconds in milliseconds
    var timeRemaining: Int = duration
) : GameObject(x, y, 20f, 20f, 0f, 50f) { // Falls down at 50 pixels per second
    
    val isExpired: Boolean
        get() = timeRemaining <= 0
    
    fun update(deltaTime: Float) {
        super.update(deltaTime)
        timeRemaining -= (deltaTime * 1000).toInt()
    }
}

/**
 * Wall game object
 */
class Wall(
    x: Float,
    y: Float,
    width: Float,
    height: Float
) : GameObject(x, y, width, height) {
    // Walls are static, no update needed
}

/**
 * Laser beam for laser paddle power-up
 */
class LaserBeam(
    x: Float,
    y: Float,
    var targetY: Float,
    var damage: Int = 1
) : GameObject(x, y, 2f, targetY - y, 0f, 800f) { // Moves up at 800 pixels per second
    
    val isExpired: Boolean
        get() = y <= targetY
}

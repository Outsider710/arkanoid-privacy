package pl.nandware.arkanoid.core.game.engine.physics

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import pl.nandware.arkanoid.core.game.engine.model.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

/**
 * Physics engine for the game
 */
@Singleton
class PhysicsEngine @Inject constructor() {
    
    private val _events = MutableSharedFlow<GameEvent>()
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()
    
    private var gameState = GameState()
    private var physicsConfig = PhysicsConfig()
    
    // Game objects
    private var ball: Ball? = null
    private var paddle: Paddle? = null
    private var bricks = mutableListOf<Brick>()
    private var powerUps = mutableListOf<PowerUp>()
    private var laserBeams = mutableListOf<LaserBeam>()
    private var walls = mutableListOf<Wall>()
    
    // Screen boundaries
    private var screenWidth = 0f
    private var screenHeight = 0f
    
    fun initialize(
        screenWidth: Float,
        screenHeight: Float,
        levelConfig: LevelConfig
    ) {
        this.screenWidth = screenWidth
        this.screenHeight = screenHeight
        this.physicsConfig = PhysicsConfig(
            ballSpeed = levelConfig.ballSpeed,
            paddleSpeed = levelConfig.paddleSpeed
        )
        
        // Initialize game state
        gameState = GameState(
            level = levelConfig.level,
            difficulty = levelConfig.difficulty,
            targetScore = levelConfig.targetScore,
            timeRemaining = levelConfig.timeLimit
        )
        
        // Clear all objects
        clearAll()
    }
    
    fun setBall(ball: Ball) {
        this.ball = ball
    }
    
    fun setPaddle(paddle: Paddle) {
        this.paddle = paddle
    }
    
    fun addBrick(brick: Brick) {
        bricks.add(brick)
    }
    
    fun addBricks(bricks: List<Brick>) {
        this.bricks.addAll(bricks)
    }
    
    fun addWall(wall: Wall) {
        walls.add(wall)
    }
    
    fun addWalls(walls: List<Wall>) {
        this.walls.addAll(walls)
    }
    
    fun update(deltaTime: Float) {
        if (gameState.isPaused || gameState.isGameOver) return
        
        // Update ball
        ball?.let { ball ->
            ball.update(deltaTime)
            handleBallCollisions(ball)
        }
        
        // Update power-ups
        powerUps.removeAll { powerUp ->
            powerUp.update(deltaTime)
            powerUp.isExpired || powerUp.y > screenHeight
        }
        
        // Update laser beams
        laserBeams.removeAll { laser ->
            laser.update(deltaTime)
            laser.isExpired
        }
        
        // Check paddle-power-up collisions
        paddle?.let { paddle ->
            powerUps.removeAll { powerUp ->
                if (paddle.intersects(powerUp)) {
                    collectPowerUp(powerUp)
                    true
                } else false
            }
        }
        
        // Check laser-brick collisions
        laserBeams.removeAll { laser ->
            var hit = false
            bricks.removeAll { brick ->
                if (laser.intersects(brick) && !brick.isDestroyed) {
                    hit = true
                    destroyBrick(brick)
                    true
                } else false
            }
            hit
        }
        
        // Check if ball hit bottom
        ball?.let { ball ->
            if (ball.y > screenHeight) {
                handleBallBottom()
            }
        }
        
        // Check level completion
        if (bricks.all { it.isDestroyed }) {
            completeLevel()
        }
        
        // Update time remaining
        gameState.timeRemaining?.let { time ->
            if (time > 0) {
                gameState = gameState.copy(
                    timeRemaining = (time - deltaTime * 1000).toInt().coerceAtLeast(0)
                )
                if (gameState.timeRemaining == 0) {
                    gameOver()
                }
            }
        }
    }
    
    private fun handleBallCollisions(ball: Ball) {
        // Ball-wall collisions
        walls.forEach { wall ->
            if (ball.intersects(wall)) {
                handleBallWallCollision(ball, wall)
            }
        }
        
        // Ball-paddle collision
        paddle?.let { paddle ->
            if (ball.intersects(paddle)) {
                handleBallPaddleCollision(ball, paddle)
            }
        }
        
        // Ball-brick collisions
        bricks.forEach { brick ->
            if (ball.intersects(brick) && !brick.isDestroyed) {
                handleBallBrickCollision(ball, brick)
            }
        }
        
        // Ball-power-up collisions
        powerUps.forEach { powerUp ->
            if (ball.intersects(powerUp)) {
                collectPowerUp(powerUp)
            }
        }
    }
    
    private fun handleBallWallCollision(ball: Ball, wall: Wall) {
        // Determine collision side
        val ballCenterX = ball.getCenterX()
        val ballCenterY = ball.getCenterY()
        val wallCenterX = wall.getCenterX()
        val wallCenterY = wall.getCenterY()
        
        val overlapX = min(ball.x + ball.width - wall.x, wall.x + wall.width - ball.x)
        val overlapY = min(ball.y + ball.height - wall.y, wall.y + wall.height - ball.y)
        
        if (overlapX < overlapY) {
            // Horizontal collision
            ball.bounceX()
        } else {
            // Vertical collision
            ball.bounceY()
        }
        
        // Keep ball in bounds
        ball.x = ball.x.coerceIn(0f, screenWidth - ball.width)
        ball.y = ball.y.coerceIn(0f, screenHeight - ball.height)
    }
    
    private fun handleBallPaddleCollision(ball: Ball, paddle: Paddle) {
        if (paddle.isSticky) {
            // Ball sticks to paddle
            ball.velocityX = 0f
            ball.velocityY = 0f
            ball.y = paddle.y - ball.height
        } else {
            // Normal bounce
            ball.bounceOffPaddle(paddle.x, paddle.width)
            ball.y = paddle.y - ball.height
        }
    }
    
    private fun handleBallBrickCollision(ball: Ball, brick: Brick) {
        // Determine collision side
        val ballCenterX = ball.getCenterX()
        val ballCenterY = ball.getCenterY()
        val brickCenterX = brick.getCenterX()
        val brickCenterY = brick.getCenterY()
        
        val overlapX = min(ball.x + ball.width - brick.x, brick.x + brick.width - ball.x)
        val overlapY = min(ball.y + ball.height - brick.y, brick.y + brick.height - ball.y)
        
        if (overlapX < overlapY) {
            ball.bounceX()
        } else {
            ball.bounceY()
        }
        
        // Hit the brick
        if (brick.hit()) {
            destroyBrick(brick)
        }
    }
    
    private fun destroyBrick(brick: Brick) {
        val points = brick.points * (gameState.combo + 1)
        gameState = gameState.copy(
            score = gameState.score + points,
            combo = gameState.combo + 1,
            maxCombo = max(gameState.maxCombo, gameState.combo + 1)
        )
        
        _events.tryEmit(GameEvent.BrickDestroyed(brick, points))
        _events.tryEmit(GameEvent.ComboIncreased(gameState.combo))
        _events.tryEmit(GameEvent.ScoreChanged(gameState.score))
        
        // Chance to spawn power-up
        if (Math.random() < brick.powerUpChance) {
            spawnPowerUp(brick.getCenterX(), brick.getCenterY())
        }
    }
    
    private fun handleBallBottom() {
        gameState = gameState.copy(
            lives = gameState.lives - 1,
            combo = 0
        )
        
        _events.tryEmit(GameEvent.LifeLost)
        _events.tryEmit(GameEvent.ComboReset)
        _events.tryEmit(GameEvent.LivesChanged(gameState.lives))
        
        if (gameState.lives <= 0) {
            gameOver()
        } else {
            // Reset ball position
            ball?.let { ball ->
                ball.x = screenWidth / 2 - ball.radius
                ball.y = screenHeight / 2 - ball.radius
                ball.velocityX = 0f
                ball.velocityY = 0f
            }
        }
    }
    
    private fun collectPowerUp(powerUp: PowerUp) {
        gameState = gameState.copy(
            powerUps = gameState.powerUps + powerUp,
            activePowerUps = gameState.activePowerUps + (powerUp.type to powerUp.timeRemaining)
        )
        
        _events.tryEmit(GameEvent.PowerUpCollected(powerUp))
        
        // Apply power-up effect
        when (powerUp.type) {
            pl.nandware.arkanoid.core.domain.model.PowerUpType.EXTRA_LIFE -> {
                gameState = gameState.copy(lives = gameState.lives + 1)
                _events.tryEmit(GameEvent.LivesChanged(gameState.lives))
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.ENLARGE_PADDLE -> {
                paddle?.isEnlarged = true
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.SHRINK_PADDLE -> {
                paddle?.isShrunk = true
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.MULTI_BALL -> {
                // Spawn additional ball
                ball?.let { currentBall ->
                    val newBall = Ball(
                        x = currentBall.x,
                        y = currentBall.y,
                        radius = currentBall.radius,
                        speed = currentBall.speed
                    )
                    newBall.setVelocity((Math.random() * Math.PI * 2).toFloat())
                    // Add to game objects (would need to be handled by game manager)
                }
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.LASER_PADDLE -> {
                paddle?.hasLaser = true
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.STICKY_PADDLE -> {
                paddle?.isSticky = true
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.SLOW_BALL -> {
                ball?.isSlow = true
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.FAST_BALL -> {
                ball?.isFast = true
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.EXTRA_POINTS -> {
                // 2x points for next 10 seconds
                // Would need to be handled by game manager
            }
            pl.nandware.arkanoid.core.domain.model.PowerUpType.SHIELD -> {
                ball?.hasShield = true
            }
        }
    }
    
    private fun spawnPowerUp(x: Float, y: Float) {
        val powerUpType = pl.nandware.arkanoid.core.domain.model.PowerUpType.values().random()
        val powerUp = PowerUp(x, y, powerUpType)
        powerUps.add(powerUp)
    }
    
    private fun completeLevel() {
        gameState = gameState.copy(isLevelComplete = true)
        _events.tryEmit(GameEvent.LevelComplete)
    }
    
    private fun gameOver() {
        gameState = gameState.copy(isGameOver = true)
        _events.tryEmit(GameEvent.GameOver)
    }
    
    private fun clearAll() {
        ball = null
        paddle = null
        bricks.clear()
        powerUps.clear()
        laserBeams.clear()
        walls.clear()
    }
    
    // Getters
    fun getGameState(): GameState = gameState
    fun getBall(): Ball? = ball
    fun getPaddle(): Paddle? = paddle
    fun getBricks(): List<Brick> = bricks
    fun getPowerUps(): List<PowerUp> = powerUps
    fun getLaserBeams(): List<LaserBeam> = laserBeams
    fun getWalls(): List<Wall> = walls
    
    // Game control
    fun pause() {
        gameState = gameState.copy(isPaused = true)
    }
    
    fun resume() {
        gameState = gameState.copy(isPaused = false)
    }
    
    fun reset() {
        clearAll()
        gameState = GameState()
    }
}

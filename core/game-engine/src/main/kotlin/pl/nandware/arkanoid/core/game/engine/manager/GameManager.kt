package pl.nandware.arkanoid.core.game.engine.manager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pl.nandware.arkanoid.core.domain.model.DifficultyLevel
import pl.nandware.arkanoid.core.domain.model.Level
import pl.nandware.arkanoid.core.game.engine.model.*
import pl.nandware.arkanoid.core.game.engine.physics.PhysicsEngine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Main game manager that coordinates all game systems
 */
@Singleton
class GameManager @Inject constructor(
    private val physicsEngine: PhysicsEngine
) {
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
    
    private var currentLevel: Level? = null
    private var lastUpdateTime = 0L
    
    init {
        // Listen to physics engine events
        // This would be done with coroutines in a real implementation
    }
    
    fun startNewGame(level: Level) {
        currentLevel = level
        _gameState.value = GameState(
            level = 1,
            score = 0,
            lives = 3,
            difficulty = level.difficulty,
            isPaused = false,
            isGameOver = false,
            isLevelComplete = false
        )
        
        setupLevel(level)
        _isRunning.value = true
    }
    
    fun pauseGame() {
        _gameState.value = _gameState.value.copy(isPaused = true)
        physicsEngine.pause()
    }
    
    fun resumeGame() {
        _gameState.value = _gameState.value.copy(isPaused = false)
        physicsEngine.resume()
    }
    
    fun resetGame() {
        _isRunning.value = false
        physicsEngine.reset()
        _gameState.value = GameState()
    }
    
    fun update(deltaTime: Float) {
        if (!_isRunning.value || _gameState.value.isPaused) return
        
        physicsEngine.update(deltaTime)
        _gameState.value = physicsEngine.getGameState()
        
        // Handle game events
        handleGameEvents()
    }
    
    fun movePaddleLeft() {
        val paddle = physicsEngine.getPaddle()
        paddle?.let {
            it.moveLeft(0.016f, 800f) // Assuming 60 FPS
        }
    }
    
    fun movePaddleRight() {
        val paddle = physicsEngine.getPaddle()
        paddle?.let {
            it.moveRight(0.016f, 800f) // Assuming 60 FPS
        }
    }
    
    fun launchBall() {
        val ball = physicsEngine.getBall()
        ball?.let {
            if (it.velocityX == 0f && it.velocityY == 0f) {
                val angle = (Math.random() * Math.PI / 3 + Math.PI / 6).toFloat() // 30-90 degrees
                it.setVelocity(angle)
            }
        }
    }
    
    fun fireLaser() {
        val paddle = physicsEngine.getPaddle()
        val ball = physicsEngine.getBall()
        
        paddle?.let { paddle ->
            if (paddle.hasLaser) {
                val laser = LaserBeam(
                    x = paddle.getCenterX(),
                    y = paddle.y,
                    targetY = 0f
                )
                // Add laser to physics engine
                // This would be handled by the physics engine
            }
        }
    }
    
    private fun setupLevel(level: Level) {
        val screenWidth = 800f
        val screenHeight = 600f
        
        // Create level configuration
        val levelConfig = LevelConfig(
            level = level.id.toIntOrNull() ?: 1,
            difficulty = level.difficulty,
            targetScore = level.targetScore,
            timeLimit = level.timeLimit,
            ballSpeed = 300f,
            paddleSpeed = 400f,
            brickRows = 8,
            brickColumns = 10,
            powerUpChance = 0.1f,
            specialBrickChance = 0.2f
        )
        
        physicsEngine.initialize(screenWidth, screenHeight, levelConfig)
        
        // Create ball
        val ball = Ball(
            x = screenWidth / 2,
            y = screenHeight / 2,
            radius = 10f
        )
        physicsEngine.setBall(ball)
        
        // Create paddle
        val paddle = Paddle(
            x = screenWidth / 2 - 50f,
            y = screenHeight - 50f,
            width = 100f,
            height = 20f
        )
        physicsEngine.setPaddle(paddle)
        
        // Create walls
        val walls = listOf(
            Wall(0f, 0f, screenWidth, 10f), // Top
            Wall(0f, 0f, 10f, screenHeight), // Left
            Wall(screenWidth - 10f, 0f, 10f, screenHeight) // Right
        )
        physicsEngine.addWalls(walls)
        
        // Create bricks from level data
        val bricks = level.bricks.map { brickData ->
            Brick(
                x = brickData.x,
                y = brickData.y,
                width = brickData.width,
                height = brickData.height,
                type = brickData.type,
                points = brickData.points,
                powerUpChance = brickData.powerUpChance,
                hitsRequired = when (brickData.type) {
                    pl.nandware.arkanoid.core.domain.model.BrickType.NORMAL -> 1
                    pl.nandware.arkanoid.core.domain.model.BrickType.STRONG -> 2
                    pl.nandware.arkanoid.core.domain.model.BrickType.UNBREAKABLE -> Int.MAX_VALUE
                    pl.nandware.arkanoid.core.domain.model.BrickType.BONUS -> 1
                    pl.nandware.arkanoid.core.domain.model.BrickType.EXPLOSIVE -> 1
                }
            )
        }
        physicsEngine.addBricks(bricks)
    }
    
    private fun handleGameEvents() {
        // This would be implemented with coroutines to listen to physics engine events
        // For now, we'll just update the game state
    }
    
    // Getters for UI
    fun getCurrentScore(): Int = _gameState.value.score
    fun getCurrentLives(): Int = _gameState.value.lives
    fun getCurrentLevel(): Int = _gameState.value.level
    fun getCurrentCombo(): Int = _gameState.value.combo
    fun getMaxCombo(): Int = _gameState.value.maxCombo
    fun isGameOver(): Boolean = _gameState.value.isGameOver
    fun isLevelComplete(): Boolean = _gameState.value.isLevelComplete
    fun isPaused(): Boolean = _gameState.value.isPaused
    
    // Game objects for rendering
    fun getBall(): Ball? = physicsEngine.getBall()
    fun getPaddle(): Paddle? = physicsEngine.getPaddle()
    fun getBricks(): List<Brick> = physicsEngine.getBricks()
    fun getPowerUps(): List<PowerUp> = physicsEngine.getPowerUps()
    fun getLaserBeams(): List<LaserBeam> = physicsEngine.getLaserBeams()
    fun getWalls(): List<Wall> = physicsEngine.getWalls()
}

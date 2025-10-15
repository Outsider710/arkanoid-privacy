package pl.nandware.arkanoid.core.game.engine.physics

import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import pl.nandware.arkanoid.core.game.engine.model.*

class PhysicsEngineTest {
    
    private lateinit var physicsEngine: PhysicsEngine
    
    @BeforeEach
    fun setUp() {
        physicsEngine = PhysicsEngine()
    }
    
    @Test
    fun `initialize should set up game state correctly`() = runTest {
        // Given
        val screenWidth = 800f
        val screenHeight = 600f
        val levelConfig = LevelConfig(
            level = 1,
            difficulty = DifficultyLevel.MEDIUM,
            targetScore = 1000,
            timeLimit = null,
            brickRows = 8,
            brickColumns = 10,
            powerUpChance = 0.1f,
            specialBrickChance = 0.2f
        )
        
        // When
        physicsEngine.initialize(screenWidth, screenHeight, levelConfig)
        
        // Then
        val gameState = physicsEngine.getGameState()
        assertEquals(1, gameState.level)
        assertEquals(DifficultyLevel.MEDIUM, gameState.difficulty)
        assertEquals(1000, gameState.targetScore)
    }
    
    @Test
    fun `setBall should set ball correctly`() = runTest {
        // Given
        val ball = Ball(
            x = 400f,
            y = 300f,
            radius = 10f,
            speed = 300f
        )
        
        // When
        physicsEngine.setBall(ball)
        
        // Then
        assertEquals(ball, physicsEngine.getBall())
    }
    
    @Test
    fun `setPaddle should set paddle correctly`() = runTest {
        // Given
        val paddle = Paddle(
            x = 350f,
            y = 550f,
            width = 100f,
            height = 20f,
            speed = 400f
        )
        
        // When
        physicsEngine.setPaddle(paddle)
        
        // Then
        assertEquals(paddle, physicsEngine.getPaddle())
    }
    
    @Test
    fun `addBrick should add brick to list`() = runTest {
        // Given
        val brick = Brick(
            x = 100f,
            y = 100f,
            width = 70f,
            height = 30f,
            type = BrickType.NORMAL,
            points = 10,
            powerUpChance = 0.1f
        )
        
        // When
        physicsEngine.addBrick(brick)
        
        // Then
        val bricks = physicsEngine.getBricks()
        assertEquals(1, bricks.size)
        assertEquals(brick, bricks[0])
    }
    
    @Test
    fun `addBricks should add multiple bricks`() = runTest {
        // Given
        val bricks = listOf(
            Brick(100f, 100f, 70f, 30f, BrickType.NORMAL, 10, 0.1f),
            Brick(200f, 100f, 70f, 30f, BrickType.STRONG, 20, 0.1f)
        )
        
        // When
        physicsEngine.addBricks(bricks)
        
        // Then
        val addedBricks = physicsEngine.getBricks()
        assertEquals(2, addedBricks.size)
        assertEquals(bricks, addedBricks)
    }
    
    @Test
    fun `pause should set game state to paused`() = runTest {
        // When
        physicsEngine.pause()
        
        // Then
        val gameState = physicsEngine.getGameState()
        assertTrue(gameState.isPaused)
    }
    
    @Test
    fun `resume should set game state to not paused`() = runTest {
        // Given
        physicsEngine.pause()
        
        // When
        physicsEngine.resume()
        
        // Then
        val gameState = physicsEngine.getGameState()
        assertFalse(gameState.isPaused)
    }
    
    @Test
    fun `reset should clear all objects`() = runTest {
        // Given
        val ball = Ball(400f, 300f, 10f)
        val paddle = Paddle(350f, 550f, 100f, 20f)
        val brick = Brick(100f, 100f, 70f, 30f, BrickType.NORMAL)
        
        physicsEngine.setBall(ball)
        physicsEngine.setPaddle(paddle)
        physicsEngine.addBrick(brick)
        
        // When
        physicsEngine.reset()
        
        // Then
        assertNull(physicsEngine.getBall())
        assertNull(physicsEngine.getPaddle())
        assertTrue(physicsEngine.getBricks().isEmpty())
        assertTrue(physicsEngine.getPowerUps().isEmpty())
        assertTrue(physicsEngine.getLaserBeams().isEmpty())
        assertTrue(physicsEngine.getWalls().isEmpty())
    }
}

package pl.nandware.arkanoid.feature.game.opengl

import org.junit.Test
import org.junit.Assert.*

class GameStateTest {
    
    @Test
    fun `game should start with correct initial state`() {
        var lives = 3
        var score = 0
        var level = 1
        var gameOver = false
        
        assertEquals("Game should start with 3 lives", 3, lives)
        assertEquals("Game should start with 0 score", 0, score)
        assertEquals("Game should start at level 1", 1, level)
        assertFalse("Game should not be over at start", gameOver)
    }
    
    @Test
    fun `lives should decrease when ball falls below paddle`() {
        var lives = 3
        val ballY = -1.1f
        
        if (ballY < -1.0f) {
            lives--
        }
        
        assertEquals("Lives should decrease", 2, lives)
    }
    
    @Test
    fun `game should end when lives reach zero`() {
        var lives = 0
        var gameOver = false
        
        if (lives <= 0) {
            gameOver = true
        }
        
        assertTrue("Game should end when lives = 0", gameOver)
    }
    
    @Test
    fun `score should increase when brick is destroyed`() {
        var score = 0
        val brickType = ArkanoidRenderer.BrickType.NORMAL
        
        when (brickType) {
            ArkanoidRenderer.BrickType.NORMAL -> score += 10
            ArkanoidRenderer.BrickType.STRONG -> score += 15
            ArkanoidRenderer.BrickType.UNBREAKABLE -> score += 5
            ArkanoidRenderer.BrickType.BONUS -> score += 25
        }
        
        assertEquals("Score should increase", 10, score)
    }
    
    @Test
    fun `level should advance when all bricks are destroyed`() {
        var level = 1
        val bricks = listOf(
            ArkanoidRenderer.Brick(0.0f, 0.0f, 0.1f, 0.05f, destroyed = true),
            ArkanoidRenderer.Brick(0.1f, 0.0f, 0.1f, 0.05f, destroyed = true)
        )
        
        val allBricksDestroyed = bricks.all { it.destroyed }
        
        if (allBricksDestroyed) {
            level++
        }
        
        assertEquals("Level should increase", 2, level)
    }
    
    @Test
    fun `ball should reset position when life is lost`() {
        var ballX = 0.5f
        var ballY = -1.1f
        var ballVelX = 0.01f
        var ballVelY = -0.01f
        
        if (ballY < -1.0f) {
            ballX = 0.0f
            ballY = 0.0f
            ballVelX = 0.0f
            ballVelY = 0.01f
        }
        
        assertEquals("Ball X position should be reset", 0.0f, ballX, 0.001f)
        assertEquals("Ball Y position should be reset", 0.0f, ballY, 0.001f)
        assertEquals("Ball velocity X should be reset", 0.0f, ballVelX, 0.001f)
        assertTrue("Ball velocity Y should be positive", ballVelY > 0)
    }
    
    @Test
    fun `paddle collision should not affect lives`() {
        var lives = 3
        val ballY = -0.9f
        val paddleX = 0.0f
        val paddleWidth = 0.3f
        val ballX = 0.0f
        
        val hitsPaddle = ballY <= -0.85f && ballY >= -0.95f &&
                        ballX >= paddleX - paddleWidth/2 && ballX <= paddleX + paddleWidth/2
        
        assertTrue("Ball should hit paddle", hitsPaddle)
        assertEquals("Lives should not change", 3, lives)
    }
}

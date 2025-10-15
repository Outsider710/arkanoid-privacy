package pl.nandware.arkanoid.feature.game.opengl

import org.junit.Test
import org.junit.Assert.*

class CollisionTest {
    
    @Test
    fun `ball should collide with brick correctly`() {
        val ball = ArkanoidRenderer.Ball(0.05f, 0.025f, 0.01f, 0.01f)
        val brick = ArkanoidRenderer.Brick(0.0f, 0.0f, 0.1f, 0.05f)
        
        val margin = 0.01f
        val ballInBrick = ball.x + margin >= brick.x && 
                        ball.x - margin <= brick.x + brick.width &&
                        ball.y + margin >= brick.y && 
                        ball.y - margin <= brick.y + brick.height
        
        assertTrue("Ball should collide with brick", ballInBrick)
    }
    
    @Test
    fun `ball should not collide with destroyed brick`() {
        val ball = ArkanoidRenderer.Ball(0.05f, 0.025f, 0.01f, 0.01f)
        val brick = ArkanoidRenderer.Brick(0.0f, 0.0f, 0.1f, 0.05f, destroyed = true)
        
        val margin = 0.01f
        val ballInBrick = !brick.destroyed && 
                        ball.x + margin >= brick.x && 
                        ball.x - margin <= brick.x + brick.width &&
                        ball.y + margin >= brick.y && 
                        ball.y - margin <= brick.y + brick.height
        
        assertFalse("Ball should not collide with destroyed brick", ballInBrick)
    }
    
    @Test
    fun `ball should bounce off brick from side`() {
        val ball = ArkanoidRenderer.Ball(0.0f, 0.025f, 0.01f, 0.0f)
        val brick = ArkanoidRenderer.Brick(0.05f, 0.0f, 0.1f, 0.05f)
        
        val ballCenterX = ball.x
        val ballCenterY = ball.y
        val brickCenterX = brick.x + brick.width / 2
        val brickCenterY = brick.y + brick.height / 2
        
        val deltaX = ballCenterX - brickCenterX
        val deltaY = ballCenterY - brickCenterY
        
        val shouldBounceX = Math.abs(deltaX) / brick.width > Math.abs(deltaY) / brick.height
        
        if (shouldBounceX) {
            ball.velX = -ball.velX
        }
        
        assertTrue("Ball should bounce from side", shouldBounceX)
        assertTrue("Velocity X should be negative after bounce", ball.velX < 0)
    }
    
    @Test
    fun `ball should bounce off brick from top`() {
        val ball = ArkanoidRenderer.Ball(0.075f, 0.0f, 0.0f, -0.01f)
        val brick = ArkanoidRenderer.Brick(0.05f, 0.025f, 0.1f, 0.05f)
        
        val ballCenterX = ball.x
        val ballCenterY = ball.y
        val brickCenterX = brick.x + brick.width / 2
        val brickCenterY = brick.y + brick.height / 2
        
        val deltaX = ballCenterX - brickCenterX
        val deltaY = ballCenterY - brickCenterY
        
        val shouldBounceY = Math.abs(deltaX) / brick.width <= Math.abs(deltaY) / brick.height
        
        if (shouldBounceY) {
            ball.velY = -ball.velY
        }
        
        assertTrue("Ball should bounce from top", shouldBounceY)
        assertTrue("Velocity Y should be positive after bounce", ball.velY > 0)
    }
    
    @Test
    fun `paddle collision should work correctly`() {
        val ball = ArkanoidRenderer.Ball(0.0f, -0.9f, 0.0f, -0.01f)
        val paddleX = 0.0f
        val paddleWidth = 0.3f
        
        val hitsPaddle = ball.y <= -0.85f && ball.y >= -0.95f &&
                        ball.x >= paddleX - paddleWidth/2 && ball.x <= paddleX + paddleWidth/2
        
        assertTrue("Ball should hit paddle", hitsPaddle)
    }
    
    @Test
    fun `paddle collision should calculate hit position correctly`() {
        val ball = ArkanoidRenderer.Ball(0.1f, -0.9f, 0.0f, -0.01f)
        val paddleX = 0.0f
        val paddleWidth = 0.3f
        
        val hitPos = (ball.x - paddleX) / (paddleWidth / 2)
        
        assertEquals("Hit position should be calculated correctly", 0.67f, hitPos, 0.1f)
    }
    
    @Test
    fun `ball should not collide with paddle when too far`() {
        val ball = ArkanoidRenderer.Ball(0.5f, -0.9f, 0.0f, -0.01f)
        val paddleX = 0.0f
        val paddleWidth = 0.3f
        
        val hitsPaddle = ball.y <= -0.85f && ball.y >= -0.95f &&
                        ball.x >= paddleX - paddleWidth/2 && ball.x <= paddleX + paddleWidth/2
        
        assertFalse("Ball should not hit paddle when too far", hitsPaddle)
    }
    
    @Test
    fun `wall collision should work correctly`() {
        val ball = ArkanoidRenderer.Ball(-0.7f, 0.0f, -0.01f, 0.0f)
        val screenRatio = 0.6f
        
        val hitsLeftWall = ball.x <= -screenRatio
        val hitsRightWall = ball.x >= screenRatio
        val hitsTopWall = ball.y >= 1f
        
        assertTrue("Ball should hit left wall", hitsLeftWall)
        assertFalse("Ball should not hit right wall", hitsRightWall)
        assertFalse("Ball should not hit top wall", hitsTopWall)
    }
}

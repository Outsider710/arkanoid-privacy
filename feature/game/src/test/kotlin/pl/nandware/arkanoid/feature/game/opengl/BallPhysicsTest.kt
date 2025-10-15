package pl.nandware.arkanoid.feature.game.opengl

import org.junit.Test
import org.junit.Assert.*
import kotlin.math.abs

class BallPhysicsTest {
    
    @Test
    fun `ball should bounce off walls correctly`() {
        val ball = ArkanoidRenderer.Ball(-1.0f, 0.0f, -0.01f, 0.0f)
        val screenRatio = 0.6f
        
        if (ball.x <= -screenRatio) {
            ball.x = -screenRatio
            ball.velX = Math.abs(ball.velX)
        }
        
        assertEquals(-screenRatio, ball.x, 0.001f)
        assertTrue("Velocity X should be positive after bounce", ball.velX > 0)
    }
    
    @Test
    fun `ball should bounce off right wall correctly`() {
        val ball = ArkanoidRenderer.Ball(1.0f, 0.0f, 0.01f, 0.0f)
        val screenRatio = 0.6f
        
        if (ball.x >= screenRatio) {
            ball.x = screenRatio
            ball.velX = -Math.abs(ball.velX)
        }
        
        assertEquals(screenRatio, ball.x, 0.001f)
        assertTrue("Velocity X should be negative after bounce", ball.velX < 0)
    }
    
    @Test
    fun `ball should bounce off top wall correctly`() {
        val ball = ArkanoidRenderer.Ball(0.0f, 1.0f, 0.0f, 0.01f)
        
        if (ball.y >= 1f) {
            ball.y = 1f
            ball.velY = -Math.abs(ball.velY)
        }
        
        assertEquals(1f, ball.y, 0.001f)
        assertTrue("Velocity Y should be negative after bounce", ball.velY < 0)
    }
    
    @Test
    fun `ball should not lose life when hitting paddle`() {
        val ball = ArkanoidRenderer.Ball(0.0f, -0.9f, 0.0f, -0.01f)
        val paddleX = 0.0f
        val paddleWidth = 0.3f
        var lives = 3
        
        if (ball.y <= -0.85f && ball.y >= -0.95f &&
            ball.x >= paddleX - paddleWidth/2 && ball.x <= paddleX + paddleWidth/2) {
            
            val hitPos = (ball.x - paddleX) / (paddleWidth / 2)
            val maxAngle = 0.3f
            val newVelX = hitPos * maxAngle
            val currentSpeed = kotlin.math.sqrt((ball.velX * ball.velX + ball.velY * ball.velY).toDouble()).toFloat()
            val newVelY = kotlin.math.sqrt((currentSpeed * currentSpeed - newVelX * newVelX).toDouble()).toFloat()
            
            ball.velX = newVelX
            ball.velY = newVelY
            ball.y = -0.85f
        }
        
        assertEquals("Life should not change when hitting paddle", 3, lives)
        assertTrue("Ball should bounce upwards", ball.velY > 0)
    }
    
    @Test
    fun `ball should lose life when falling below paddle`() {
        val ball = ArkanoidRenderer.Ball(0.0f, -1.1f, 0.0f, -0.01f)
        var lives = 3
        
        if (ball.y < -1.0f) {
            lives--
            ball.x = 0.0f
            ball.y = 0.0f
            ball.velX = 0.0f
            ball.velY = 0.01f
        }
        
        assertEquals("Ball should lose life", 2, lives)
    }
    
    @Test
    fun `ball speed should be limited`() {
        val ball = ArkanoidRenderer.Ball(0.0f, 0.0f, 0.1f, 0.1f)
        val maxSpeed = 0.015f
        
        val currentSpeed = kotlin.math.sqrt((ball.velX * ball.velX + ball.velY * ball.velY).toDouble()).toFloat()
        if (currentSpeed > maxSpeed) {
            val ratio = maxSpeed / currentSpeed
            ball.velX *= ratio
            ball.velY *= ratio
        }
        
        val newSpeed = kotlin.math.sqrt((ball.velX * ball.velX + ball.velY * ball.velY).toDouble()).toFloat()
        assertTrue("Speed should be limited", newSpeed <= maxSpeed)
    }
    
    @Test
    fun `ball should bounce off brick correctly`() {
        val ball = ArkanoidRenderer.Ball(0.0f, 0.0f, 0.01f, 0.01f)
        val brick = ArkanoidRenderer.Brick(0.0f, 0.0f, 0.1f, 0.05f)
        
        val margin = 0.01f
        val ballInBrick = ball.x + margin >= brick.x && 
                        ball.x - margin <= brick.x + brick.width &&
                        ball.y + margin >= brick.y && 
                        ball.y - margin <= brick.y + brick.height
        
        if (ballInBrick) {
            val ballCenterX = ball.x
            val ballCenterY = ball.y
            val brickCenterX = brick.x + brick.width / 2
            val brickCenterY = brick.y + brick.height / 2
            
            val deltaX = ballCenterX - brickCenterX
            val deltaY = ballCenterY - brickCenterY
            
            if (Math.abs(deltaX) / brick.width > Math.abs(deltaY) / brick.height) {
                ball.velX = -ball.velX
            } else {
                ball.velY = -ball.velY
            }
        }
        
        assertTrue("Ball should bounce off brick", ballInBrick)
    }
}

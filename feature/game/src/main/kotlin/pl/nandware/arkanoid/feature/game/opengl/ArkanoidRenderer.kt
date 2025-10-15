package pl.nandware.arkanoid.feature.game.opengl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import timber.log.Timber

class ArkanoidRenderer(
    private val hapticManager: pl.nandware.arkanoid.core.data.haptic.HapticManager? = null,
    private val audioManager: pl.nandware.arkanoid.core.data.audio.AudioManager? = null,
    private val currentProfile: pl.nandware.arkanoid.core.domain.model.Profile? = null
) : GLSurfaceView.Renderer {
    
    init {
        // ArkanoidRenderer initialized
    }
    
    private fun createNewBall(speedMultiplier: Float = 1f): Ball {
        val randomAngle = (Math.random() * Math.PI / 6) - Math.PI / 12 // -15° do +15° (mniejszy kąt)
        val baseSpeed = 0.008f // Znacznie wolniejsza prędkość bazowa
        val speed = (baseSpeed + (level * 0.001f)) * speedMultiplier // Wolniejszy wzrost z poziomem
        // Piłka powinna zaczynać od paletki, nie od środka planszy
        return Ball(0f, -0.8f, (Math.sin(randomAngle) * speed).toFloat(), (Math.cos(randomAngle) * speed).toFloat())
    }

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    
    // Shader variables
    private var shaderProgram = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var mvpMatrixHandle = 0

    // Game state
    var paddleX = 0f
    private var paddleWidth = 0.3f // Normalna szerokość paletki
    private var score = 0
    private var lives = 3
    private var level = 1
    private var screenRatio = 1.0f
    private var gameOver = false
    private var gameStartTime = System.currentTimeMillis()
    private var gameEndTime = 0L
    private var onScoreSaved: ((Int, Int, Long) -> Unit)? = null
    private var isLevelGenerated = false
    
    // Ball system
    data class Ball(var x: Float, var y: Float, var velX: Float, var velY: Float, var canPassThrough: Boolean = false)
    private val balls = mutableListOf<Ball>()

    // Brick positions
    private val bricks = mutableListOf<Brick>()

    // Power-ups
    data class PowerUp(var x: Float, var y: Float, var type: Int, var active: Boolean = true)
    private val powerUps = mutableListOf<PowerUp>()

    data class Brick(
        val x: Float,
        val y: Float,
        val width: Float,
        val height: Float,
        var destroyed: Boolean = false,
        val type: BrickType = BrickType.NORMAL,
        var hits: Int = 1
    )
    
    enum class BrickType {
        NORMAL,     // 1 uderzenie
        STRONG,     // 2 uderzenia
        UNBREAKABLE, // Niezniszczalny
        BONUS       // Dodatkowe punkty
    }

    init {
        generateLevel()
        // Dodaj pierwszą piłkę z lepszą prędkością i losowym kierunkiem
        balls.add(createNewBall())
    }

    private fun generateLevel() {
        bricks.clear()
        val cols = 10
        val brickWidth = (screenRatio * 1.8f) / cols
        val brickHeight = 0.05f
        val spacing = 0.01f
        val startY = 0.7f
        val startX = -screenRatio + spacing

        // Generuj planszę w zależności od poziomu
        val rows = minOf(5 + (level - 1) / 3, 8) // Więcej rzędów na wyższych poziomach
        val pattern = generateBrickPattern(level, rows, cols)

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val x = startX + col * (brickWidth + spacing)
                val y = startY - row * (brickHeight + spacing)
                val brickType = pattern[row][col]
                
                if (brickType != null) {
                    val hits = when (brickType) {
                        BrickType.NORMAL -> 1
                        BrickType.STRONG -> 2
                        BrickType.UNBREAKABLE -> 999
                        BrickType.BONUS -> 1
                    }
                    
                    bricks.add(Brick(x, y, brickWidth, brickHeight, false, brickType, hits))
                }
            }
        }
    }
    
    private fun generateBrickPattern(level: Int, rows: Int, cols: Int): Array<Array<BrickType?>> {
        val pattern = Array(rows) { arrayOfNulls<BrickType?>(cols) }
        val random = java.util.Random()
        
        // Poziom 1-3: Proste plansze
        if (level <= 3) {
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    if (random.nextFloat() < 0.8f) { // 80% szans na cegłę
                        pattern[row][col] = BrickType.NORMAL
                    }
                }
            }
        }
        // Poziom 4-6: Dodaj mocne cegły
        else if (level <= 6) {
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val rand = random.nextFloat()
                    pattern[row][col] = when {
                        rand < 0.6f -> BrickType.NORMAL
                        rand < 0.8f -> BrickType.STRONG
                        rand < 0.9f -> BrickType.BONUS
                        else -> null
                    }
                }
            }
        }
        // Poziom 7-10: Dodaj niezniszczalne cegły
        else if (level <= 10) {
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val rand = random.nextFloat()
                    pattern[row][col] = when {
                        rand < 0.4f -> BrickType.NORMAL
                        rand < 0.6f -> BrickType.STRONG
                        rand < 0.7f -> BrickType.BONUS
                        rand < 0.85f -> BrickType.UNBREAKABLE
                        else -> null
                    }
                }
            }
        }
        // Poziom 11+: Bardzo trudne plansze
        else {
            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    val rand = random.nextFloat()
                    pattern[row][col] = when {
                        rand < 0.3f -> BrickType.NORMAL
                        rand < 0.5f -> BrickType.STRONG
                        rand < 0.6f -> BrickType.BONUS
                        rand < 0.8f -> BrickType.UNBREAKABLE
                        else -> null
                    }
                }
            }
        }
        
        // Upewnij się, że jest przynajmniej jedna cegła w każdym rzędzie
        for (row in 0 until rows) {
            val hasBrick = pattern[row].any { it != null }
            if (!hasBrick) {
                val randomCol = random.nextInt(cols)
                pattern[row][randomCol] = BrickType.NORMAL
            }
        }
        
        return pattern
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Ciemny retro niebieski jak stare CRT monitory
        GLES20.glClearColor(0.0f, 0.05f, 0.15f, 1.0f)
        initShaders()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)

        screenRatio = width.toFloat() / height.toFloat()
        // Fix aspect ratio for proper circle rendering
        Matrix.orthoM(projectionMatrix, 0, -screenRatio, screenRatio, -1f, 1f, -1f, 1f)
        
        // Regenerate level with correct screen ratio only if not already generated
        if (!isLevelGenerated) {
            generateLevel()
            isLevelGenerated = true
        }
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        // Update game logic
        updateGame()

        // Use projection matrix directly for 2D orthographic view
        System.arraycopy(projectionMatrix, 0, mvpMatrix, 0, 16)

        // Draw paddle (dynamic width) - jasny biały pixel
        drawPixelatedRectangle(paddleX - paddleWidth/2, -0.9f, paddleWidth, 0.05f, 1f, 1f, 1f)

        // Draw balls - jasne pixelowe kolory
        balls.forEach { ball ->
            val color = if (ball.canPassThrough) 
                Triple(1f, 1f, 0f)    // Żółty (power-up)
            else 
                Triple(1f, 1f, 1f)    // Biały (normalny)
            drawPixelatedCircle(ball.x, ball.y, 0.02f, color.first, color.second, color.third)
        }

        // Draw bricks - klasyczne 8-bitowe kolory
        bricks.forEach { brick ->
            if (!brick.destroyed) {
                val (r, g, b) = when (brick.type) {
                    BrickType.NORMAL -> when (brick.hits) {
                        1 -> Triple(1f, 0f, 0f)    // Czerwony
                        else -> Triple(1f, 0.5f, 0f) // Pomarańczowy
                    }
                    BrickType.STRONG -> Triple(0f, 0f, 1f)         // Niebieski
                    BrickType.UNBREAKABLE -> Triple(0.5f, 0.5f, 0.5f) // Szary
                    BrickType.BONUS -> Triple(1f, 1f, 0f)          // Żółty
                }
                drawPixelatedRectangle(brick.x, brick.y, brick.width, brick.height, r, g, b)
            }
        }

        // Draw power-ups
        powerUps.forEach { powerUp ->
            if (powerUp.active) {
                val (r, g, b) = when (powerUp.type) {
                    0 -> Triple(0f, 1f, 0f)  // Green - extra life
                    1 -> Triple(0f, 0.5f, 1f)  // Light Blue - enlarge paddle
                    2 -> Triple(1f, 0f, 1f)  // Magenta - duplicate balls
                    3 -> Triple(1f, 1f, 0f)  // Yellow - pass through
                    else -> Triple(1f, 1f, 1f)  // White
                }
                // Power-upy jako małe pixelowe kwadraty
                drawPixelatedRectangle(powerUp.x - 0.025f, powerUp.y - 0.025f, 0.05f, 0.05f, r, g, b)
            }
        }
    }

    private fun updateGame() {
        // Update all balls
        balls.forEach { ball ->
            // Ograniczenie prędkości - maksymalna prędkość
            val maxSpeed = 0.015f
            val currentSpeed = kotlin.math.sqrt((ball.velX * ball.velX + ball.velY * ball.velY).toDouble()).toFloat()
            if (currentSpeed > maxSpeed) {
                val ratio = maxSpeed / currentSpeed
                ball.velX *= ratio
                ball.velY *= ratio
            }
            
            ball.x += ball.velX
            ball.y += ball.velY

            // Ball collision with walls
            if (ball.x <= -screenRatio) {
                ball.x = -screenRatio
                ball.velX = Math.abs(ball.velX) // Usuń spowalnianie
                hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.WALL_HIT)
                audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.WALL_HIT)
            }
            if (ball.x >= screenRatio) {
                ball.x = screenRatio
                ball.velX = -Math.abs(ball.velX) // Usuń spowalnianie
                hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.WALL_HIT)
                audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.WALL_HIT)
            }
            if (ball.y >= 1f) {
                ball.y = 1f
                ball.velY = -Math.abs(ball.velY) // Usuń spowalnianie
                hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.WALL_HIT)
                audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.WALL_HIT)
            }

            // Ball collision with paddle - tylko gdy piłka leci w dół
            if (ball.y <= -0.85f && ball.y >= -0.95f &&
                ball.x >= paddleX - paddleWidth/2 && ball.x <= paddleX + paddleWidth/2 && 
                ball.velY < 0) { // Tylko gdy piłka leci w dół
                
                // Pozycja uderzenia względem środka paletki (-1 do 1)
                val hitPos = (ball.x - paddleX) / (paddleWidth / 2)
                
                // Kąt odbicia zależny od pozycji uderzenia - prostsza fizyka
                val angle = hitPos * 0.5f // Kąt w zakresie -0.5 do 0.5
                
                // Zachowaj prędkość bazową
                val baseSpeed = 0.01f
                
                // Nowa prędkość X zależy od kąta
                ball.velX = angle * baseSpeed * 2f
                
                // Prędkość Y - zawsze w górę (dodatnia)
                ball.velY = baseSpeed
                
                // Ustaw pozycję piłki tuż nad paletką
                ball.y = -0.85f
                
                hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.PADDLE_HIT)
                audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.PADDLE_HIT)
            }
        }

        // Ball collision with bricks
        balls.forEach { ball ->
            bricks.forEach { brick ->
                if (!brick.destroyed) {
                    // Sprawdź czy piłka jest w obszarze cegły z marginesem
                    val margin = 0.01f
                    val ballInBrick = ball.x + margin >= brick.x && 
                                    ball.x - margin <= brick.x + brick.width &&
                                    ball.y + margin >= brick.y && 
                                    ball.y - margin <= brick.y + brick.height
                    
                    if (ballInBrick) {
                        if (!ball.canPassThrough) {
                            // Obsługa różnych typów cegieł
                            when (brick.type) {
                                    BrickType.NORMAL -> {
                                    brick.destroyed = true
                                    score += 10
                                hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.BRICK_HIT)
                                audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.BRICK_HIT)
                                }
                                BrickType.STRONG -> {
                                    brick.hits--
                                    if (brick.hits <= 0) {
                                        brick.destroyed = true
                                        hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.BRICK_HIT)
                                    }
                                    audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.BRICK_STRONG_HIT)
                                    score += 15
                                }
                                BrickType.UNBREAKABLE -> {
                                    score += 5
                                    audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.BRICK_UNBREAKABLE_HIT)
                                }
                                BrickType.BONUS -> {
                                    brick.destroyed = true
                                    score += 25
                                    hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.BRICK_HIT)
                                    audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.BRICK_BONUS_HIT)
                                }
                                }
                            
                            // Lepsze odbicie - sprawdź z której strony piłka uderzyła
                            val ballCenterX = ball.x
                            val ballCenterY = ball.y
                            val brickCenterX = brick.x + brick.width / 2
                            val brickCenterY = brick.y + brick.height / 2
                            
                            val deltaX = ballCenterX - brickCenterX
                            val deltaY = ballCenterY - brickCenterY
                            
                            // Odbij w zależności od tego, z której strony uderzyła
                            if (Math.abs(deltaX) / brick.width > Math.abs(deltaY) / brick.height) {
                                // Uderzenie z boku
                                ball.velX = -ball.velX
                            } else {
                                // Uderzenie z góry/dołu
                                ball.velY = -ball.velY
                            }

                            // 30% chance to drop power-up (tylko dla zniszczonych cegieł)
                            if (brick.destroyed && Math.random() < 0.3) {
                                val powerUpType = (Math.random() * 4).toInt() // 0-3 for 4 types
                                powerUps.add(PowerUp(brick.x + brick.width/2, brick.y, powerUpType))
                                Timber.d("Power-up dropped: type $powerUpType")
                            }
                        }
                        // If canPassThrough, just destroy brick without bouncing
                        else {
                            if (brick.type != BrickType.UNBREAKABLE) {
                                brick.destroyed = true
                                score += when (brick.type) {
                                    BrickType.NORMAL -> 10
                                    BrickType.STRONG -> 15
                                    BrickType.BONUS -> 25
                                    else -> 10
                                }
                            }
                        }
                    }
                }
            }
        }

        // Check if all bricks are destroyed (next level)
        val allBricksDestroyed = bricks.all { it.destroyed }
        if (allBricksDestroyed && bricks.isNotEmpty()) {
            level++
            hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.LEVEL_UP)
            audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.LEVEL_UP)
            Timber.i("Level up to $level")
            
            // Reset balls and generate new level - piłka powinna zaczynać od paletki
            balls.clear()
            balls.add(createNewBall())
            powerUps.clear()
            isLevelGenerated = false
            generateLevel()
            isLevelGenerated = true
        }

        // Check if all balls fell below paddle
        val activeBalls = balls.filter { it.y >= -1f }
        if (activeBalls.isEmpty()) {
            lives--
            
            // Odtwórz dźwięk i wibrację utraty życia
            hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.PADDLE_HIT)
            audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.BALL_LOST)
            Timber.d("Ball lost! Lives remaining: $lives")
            
            if (lives > 0) {
                // Reset balls - piłka powinna zaczynać od paletki
                balls.clear()
                balls.add(createNewBall())
                
                // Resetuj bonusy po utracie życia
                paddleWidth = 0.3f // Normalna szerokość paletki
                balls.forEach { it.canPassThrough = false } // Wyłącz przechodzenie przez cegły
                powerUps.clear() // Usuń wszystkie aktywne power-upy
                Timber.d("Bonuses reset. Lives: $lives")
            } else {
                // Game over
                gameOver = true
                gameEndTime = System.currentTimeMillis() // Zatrzymaj timer
                hapticManager?.vibrate(currentProfile, pl.nandware.arkanoid.core.data.haptic.VibrationType.GAME_OVER)
                audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.GAME_OVER)
                saveScore()
                Timber.i("Game Over! Final score: $score")
            }
        }

        // Update power-ups
        powerUps.forEach { powerUp ->
            if (powerUp.active) {
                powerUp.y -= 0.01f // Fall down

                // Check collision with paddle
                if (powerUp.y <= -0.85f && powerUp.y >= -0.95f &&
                    powerUp.x >= paddleX - paddleWidth/2 && powerUp.x <= paddleX + paddleWidth/2) {
                    powerUp.active = false
                    audioManager?.playSound(currentProfile, pl.nandware.arkanoid.core.data.audio.SoundType.POWER_UP)
                    // Apply power-up effect
                    when (powerUp.type) {
                        0 -> {
                            // Extra life - max 5
                            if (lives < 5) {
                                lives++
                                Timber.d("Power-up: Extra life (Lives: $lives)")
                            } else {
                                Timber.d("Power-up: Max lives reached")
                                score += 50 // Dodatkowe punkty zamiast życia
                            }
                        }
                        1 -> {
                            paddleWidth = (paddleWidth * 1.5f).coerceAtMost(0.6f) // Enlarge paddle
                            Timber.d("Power-up: Enlarge paddle")
                        }
                        2 -> {
                            // Duplicate all balls
                            val currentBalls = balls.toList()
                            currentBalls.forEach { ball ->
                                balls.add(Ball(ball.x, ball.y, -ball.velX, ball.velY, ball.canPassThrough))
                            }
                            Timber.d("Power-up: Duplicate balls (Total: ${balls.size})")
                        }
                        3 -> {
                            // Make all balls pass through bricks
                            balls.forEach { ball ->
                                ball.canPassThrough = true
                            }
                            Timber.d("Power-up: Pass through bricks")
                        }
                    }
                }

                // Remove if fell off screen
                if (powerUp.y < -1f) {
                    powerUp.active = false
                }
            }
        }
        powerUps.removeAll { !it.active }

        // Check if level complete
        if (bricks.all { it.destroyed }) {
            level++
            generateLevel()
            powerUps.clear()
            balls.clear()
            val randomAngle = (Math.random() * Math.PI / 4) - Math.PI / 8
            val speed = 0.02f + (level * 0.005f) // Zwiększ prędkość z poziomem
            balls.add(Ball(0f, 0f, (Math.sin(randomAngle) * speed).toFloat(), (Math.cos(randomAngle) * speed).toFloat()))
        }
    }

    private fun initShaders() {
        val vertexShader = """
            uniform mat4 uMVPMatrix;
            attribute vec4 vPosition;
            void main() {
                gl_Position = uMVPMatrix * vPosition;
            }
        """.trimIndent()

        val fragmentShader = """
            precision mediump float;
            uniform vec4 vColor;
            void main() {
                gl_FragColor = vColor;
            }
        """.trimIndent()

        shaderProgram = createShaderProgram(vertexShader, fragmentShader)
        positionHandle = GLES20.glGetAttribLocation(shaderProgram, "vPosition")
        colorHandle = GLES20.glGetUniformLocation(shaderProgram, "vColor")
        mvpMatrixHandle = GLES20.glGetUniformLocation(shaderProgram, "uMVPMatrix")
    }

    private fun drawRectangle(x: Float, y: Float, width: Float, height: Float, r: Float, g: Float, b: Float) {
        val vertices = floatArrayOf(
            x, y, 0f,
            x + width, y, 0f,
            x, y + height, 0f,
            x + width, y + height, 0f
        )

        val vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        vertexBuffer.put(vertices)
        vertexBuffer.position(0)

        GLES20.glUseProgram(shaderProgram)

        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniform4f(colorHandle, r, g, b, 1f)

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        GLES20.glDisableVertexAttribArray(positionHandle)
    }
    
    // Pixelowany prostokąt z ramką w stylu 8-bit
    private fun drawPixelatedRectangle(x: Float, y: Float, width: Float, height: Float, r: Float, g: Float, b: Float) {
        // Rysuj wypełnienie
        drawRectangle(x, y, width, height, r, g, b)
        
        // Rysuj czarną ramkę dla efektu pixelowego
        val borderWidth = 0.002f
        // Górna krawędź
        drawRectangle(x, y + height - borderWidth, width, borderWidth, 0f, 0f, 0f)
        // Dolna krawędź
        drawRectangle(x, y, width, borderWidth, 0f, 0f, 0f)
        // Lewa krawędź
        drawRectangle(x, y, borderWidth, height, 0f, 0f, 0f)
        // Prawa krawędź
        drawRectangle(x + width - borderWidth, y, borderWidth, height, 0f, 0f, 0f)
    }

    private fun drawCircle(centerX: Float, centerY: Float, radius: Float, r: Float, g: Float, b: Float) {
        val segments = 20
        val vertices = FloatArray((segments + 2) * 3)

        // Center vertex
        vertices[0] = centerX
        vertices[1] = centerY
        vertices[2] = 0f

        // Circle vertices
        for (i in 0..segments) {
            val angle = 2.0 * Math.PI * i / segments
            val x = centerX + radius * Math.cos(angle).toFloat()
            val y = centerY + radius * Math.sin(angle).toFloat()

            vertices[(i + 1) * 3] = x
            vertices[(i + 1) * 3 + 1] = y
            vertices[(i + 1) * 3 + 2] = 0f
        }

        val vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        vertexBuffer.put(vertices)
        vertexBuffer.position(0)

        GLES20.glUseProgram(shaderProgram)

        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniform4f(colorHandle, r, g, b, 1f)

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_FAN, 0, segments + 2)

        GLES20.glDisableVertexAttribArray(positionHandle)
    }
    
    // Pixelowany kwadrat zamiast koła dla efektu 8-bit
    private fun drawPixelatedCircle(centerX: Float, centerY: Float, radius: Float, r: Float, g: Float, b: Float) {
        // Rysuj jako kwadrat z ramką
        val size = radius * 1.5f
        drawPixelatedRectangle(centerX - size/2, centerY - size/2, size, size, r, g, b)
    }

    private fun createShaderProgram(vertexShaderCode: String, fragmentShaderCode: String): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)

        return program
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, shaderCode)
        GLES20.glCompileShader(shader)
        return shader
    }

    fun updatePaddle(x: Float) {
        paddleX = x.coerceIn(-screenRatio + 0.15f, screenRatio - 0.15f)
    }

    fun getScore(): Int = score
    fun getLives(): Int = lives
    fun getLevel(): Int = level
    fun isGameOver(): Boolean = gameOver
    fun getGameStartTime(): Long = gameStartTime
    
    fun setOnScoreSaved(callback: (Int, Int, Long) -> Unit) {
        onScoreSaved = callback
    }
    
    private fun saveScore() {
        val timePlayed = if (gameEndTime > 0) {
            gameEndTime - gameStartTime
        } else {
            System.currentTimeMillis() - gameStartTime
        }
        onScoreSaved?.invoke(score, level, timePlayed)
    }
    
    fun resetGame() {
        score = 0
        lives = 3
        level = 1
        gameOver = false
        gameStartTime = System.currentTimeMillis()
        gameEndTime = 0L // Resetuj timer końca gry
        paddleWidth = 0.3f
        balls.clear()
        balls.add(createNewBall())
        powerUps.clear()
        isLevelGenerated = false // Reset flag
        generateLevel()
        isLevelGenerated = true
    }
    
    // ===== DEBUG FUNCTIONS =====
    
    fun debugLevelUp() {
        if (!gameOver) {
            level++
            balls.clear()
            balls.add(createNewBall())
            powerUps.clear()
            isLevelGenerated = false
            generateLevel()
            isLevelGenerated = true
            Timber.d("DEBUG: Level up to $level")
        }
    }
    
    fun debugAddBall() {
        if (!gameOver && balls.size < 5) {
            balls.add(createNewBall())
            Timber.d("DEBUG: Ball added (Total: ${balls.size})")
        }
    }
    
    fun debugAddLife() {
        if (!gameOver && lives < 5) {
            lives++
            Timber.d("DEBUG: Life added (Total: $lives)")
        }
    }
    
    fun debugRemoveLife() {
        if (!gameOver && lives > 1) {
            lives--
            Timber.d("DEBUG: Life removed (Total: $lives)")
        }
    }
    
}

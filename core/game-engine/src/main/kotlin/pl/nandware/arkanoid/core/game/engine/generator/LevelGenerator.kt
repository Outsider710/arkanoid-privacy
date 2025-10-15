package pl.nandware.arkanoid.core.game.engine.generator

import pl.nandware.arkanoid.core.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Generates random levels for the game
 */
@Singleton
class LevelGenerator @Inject constructor() {
    
    private val screenWidth = 800f
    private val screenHeight = 600f
    private val brickWidth = 70f
    private val brickHeight = 30f
    private val brickSpacing = 5f
    private val topMargin = 50f
    private val sideMargin = 50f
    
    fun generateLevel(
        level: Int,
        difficulty: DifficultyLevel
    ): Level {
        val config = getLevelConfig(level, difficulty)
        
        val bricks = generateBrickLayout(config)
        val powerUps = generatePowerUps(config)
        
        return Level(
            id = level.toString(),
            name = "Level $level",
            difficulty = difficulty,
            targetScore = config.targetScore,
            timeLimit = config.timeLimit,
            bricks = bricks,
            powerUps = powerUps,
            background = "level_${level % 5}", // Cycle through 5 backgrounds
            music = "level_${level % 3}" // Cycle through 3 music tracks
        )
    }
    
    private fun getLevelConfig(level: Int, difficulty: DifficultyLevel): LevelConfig {
        val baseMultiplier = when (difficulty) {
            DifficultyLevel.EASY -> 0.8f
            DifficultyLevel.MEDIUM -> 1.0f
            DifficultyLevel.HARD -> 1.3f
            DifficultyLevel.EXPERT -> 1.6f
        }
        
        val levelMultiplier = 1 + (level - 1) * 0.1f
        
        return LevelConfig(
            level = level,
            difficulty = difficulty,
            targetScore = (1000 * baseMultiplier * levelMultiplier).toInt(),
            timeLimit = if (level % 5 == 0) (120 * baseMultiplier).toInt() else null, // Time limit every 5 levels
            brickRows = (6 + level / 3).coerceAtMost(12),
            brickColumns = 10,
            powerUpChance = (0.1f * baseMultiplier).coerceAtMost(0.3f),
            specialBrickChance = (0.2f * baseMultiplier).coerceAtMost(0.5f)
        )
    }
    
    private fun generateBrickLayout(config: LevelConfig): List<BrickData> {
        val bricks = mutableListOf<BrickData>()
        val availableWidth = screenWidth - 2 * sideMargin
        val totalBrickWidth = brickWidth + brickSpacing
        val maxColumns = (availableWidth / totalBrickWidth).toInt().coerceAtMost(config.brickColumns)
        
        val startX = (screenWidth - (maxColumns * totalBrickWidth - brickSpacing)) / 2
        
        for (row in 0 until config.brickRows) {
            for (col in 0 until maxColumns) {
                val x = startX + col * totalBrickWidth
                val y = topMargin + row * (brickHeight + brickSpacing)
                
                val brickType = determineBrickType(row, col, config)
                val points = calculatePoints(brickType, row, config)
                val powerUpChance = calculatePowerUpChance(brickType, config)
                
                bricks.add(
                    BrickData(
                        x = x,
                        y = y,
                        width = brickWidth,
                        height = brickHeight,
                        type = brickType,
                        points = points,
                        powerUpChance = powerUpChance
                    )
                )
            }
        }
        
        return bricks
    }
    
    private fun determineBrickType(row: Int, col: Int, config: LevelConfig): BrickType {
        val random = Random.nextFloat()
        
        return when {
            // Unbreakable bricks in corners
            (row == 0 && col == 0) || (row == 0 && col == config.brickColumns - 1) ||
            (row == config.brickRows - 1 && col == 0) || (row == config.brickRows - 1 && col == config.brickColumns - 1) -> {
                BrickType.UNBREAKABLE
            }
            // Special bricks based on chance
            random < config.specialBrickChance -> {
                when (Random.nextInt(4)) {
                    0 -> BrickType.STRONG
                    1 -> BrickType.BONUS
                    2 -> BrickType.EXPLOSIVE
                    else -> BrickType.NORMAL
                }
            }
            // Normal bricks
            else -> BrickType.NORMAL
        }
    }
    
    private fun calculatePoints(brickType: BrickType, row: Int, config: LevelConfig): Int {
        val basePoints = when (brickType) {
            BrickType.NORMAL -> 10
            BrickType.STRONG -> 20
            BrickType.UNBREAKABLE -> 0
            BrickType.BONUS -> 50
            BrickType.EXPLOSIVE -> 15
        }
        
        val rowMultiplier = 1 + row * 0.1f
        val difficultyMultiplier = when (config.difficulty) {
            DifficultyLevel.EASY -> 0.8f
            DifficultyLevel.MEDIUM -> 1.0f
            DifficultyLevel.HARD -> 1.2f
            DifficultyLevel.EXPERT -> 1.5f
        }
        
        return (basePoints * rowMultiplier * difficultyMultiplier).toInt()
    }
    
    private fun calculatePowerUpChance(brickType: BrickType, config: LevelConfig): Float {
        val baseChance = when (brickType) {
            BrickType.NORMAL -> config.powerUpChance
            BrickType.STRONG -> config.powerUpChance * 1.5f
            BrickType.UNBREAKABLE -> 0f
            BrickType.BONUS -> config.powerUpChance * 2f
            BrickType.EXPLOSIVE -> config.powerUpChance * 1.2f
        }
        
        return baseChance.coerceAtMost(0.5f)
    }
    
    private fun generatePowerUps(config: LevelConfig): List<PowerUpData> {
        val powerUps = mutableListOf<PowerUpData>()
        
        // Add some pre-placed power-ups for special levels
        if (config.level % 10 == 0) {
            // Boss level - more power-ups
            for (i in 0 until 3) {
                powerUps.add(
                    PowerUpData(
                        x = screenWidth / 2 + (i - 1) * 100f,
                        y = screenHeight / 2,
                        type = PowerUpType.values().random(),
                        duration = 15000 // 15 seconds
                    )
                )
            }
        }
        
        return powerUps
    }
    
    fun generatePatternLevel(
        level: Int,
        difficulty: DifficultyLevel,
        pattern: BrickPattern
    ): Level {
        val config = getLevelConfig(level, difficulty)
        val bricks = generatePatternBricks(pattern, config)
        
        return Level(
            id = "pattern_${level}",
            name = "Pattern Level $level",
            difficulty = difficulty,
            targetScore = config.targetScore,
            timeLimit = config.timeLimit,
            bricks = bricks,
            powerUps = emptyList(),
            background = "pattern_${pattern.name.lowercase()}",
            music = "pattern_${pattern.name.lowercase()}"
        )
    }
    
    private fun generatePatternBricks(pattern: BrickPattern, config: LevelConfig): List<BrickData> {
        val bricks = mutableListOf<BrickData>()
        val availableWidth = screenWidth - 2 * sideMargin
        val totalBrickWidth = brickWidth + brickSpacing
        val maxColumns = (availableWidth / totalBrickWidth).toInt().coerceAtMost(config.brickColumns)
        
        val startX = (screenWidth - (maxColumns * totalBrickWidth - brickSpacing)) / 2
        
        when (pattern) {
            BrickPattern.PYRAMID -> {
                for (row in 0 until config.brickRows) {
                    val bricksInRow = maxColumns - row
                    val startCol = row / 2
                    
                    for (col in 0 until bricksInRow) {
                        val x = startX + (startCol + col) * totalBrickWidth
                        val y = topMargin + row * (brickHeight + brickSpacing)
                        
                        bricks.add(createBrickData(x, y, row, config))
                    }
                }
            }
            BrickPattern.CHESS -> {
                for (row in 0 until config.brickRows) {
                    for (col in 0 until maxColumns) {
                        if ((row + col) % 2 == 0) {
                            val x = startX + col * totalBrickWidth
                            val y = topMargin + row * (brickHeight + brickSpacing)
                            
                            bricks.add(createBrickData(x, y, row, config))
                        }
                    }
                }
            }
            BrickPattern.BORDER -> {
                for (row in 0 until config.brickRows) {
                    for (col in 0 until maxColumns) {
                        if (row == 0 || row == config.brickRows - 1 || 
                            col == 0 || col == maxColumns - 1) {
                            val x = startX + col * totalBrickWidth
                            val y = topMargin + row * (brickHeight + brickSpacing)
                            
                            bricks.add(createBrickData(x, y, row, config))
                        }
                    }
                }
            }
            BrickPattern.CROSS -> {
                val centerRow = config.brickRows / 2
                val centerCol = maxColumns / 2
                
                for (row in 0 until config.brickRows) {
                    for (col in 0 until maxColumns) {
                        if (row == centerRow || col == centerCol) {
                            val x = startX + col * totalBrickWidth
                            val y = topMargin + row * (brickHeight + brickSpacing)
                            
                            bricks.add(createBrickData(x, y, row, config))
                        }
                    }
                }
            }
        }
        
        return bricks
    }
    
    private fun createBrickData(x: Float, y: Float, row: Int, config: LevelConfig): BrickData {
        val brickType = determineBrickType(row, 0, config)
        val points = calculatePoints(brickType, row, config)
        val powerUpChance = calculatePowerUpChance(brickType, config)
        
        return BrickData(
            x = x,
            y = y,
            width = brickWidth,
            height = brickHeight,
            type = brickType,
            points = points,
            powerUpChance = powerUpChance
        )
    }
}

data class LevelConfig(
    val level: Int,
    val difficulty: DifficultyLevel,
    val targetScore: Int,
    val timeLimit: Int?,
    val brickRows: Int,
    val brickColumns: Int,
    val powerUpChance: Float,
    val specialBrickChance: Float
)

enum class BrickPattern {
    PYRAMID,
    CHESS,
    BORDER,
    CROSS
}

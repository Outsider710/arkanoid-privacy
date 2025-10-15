package pl.nandware.arkanoid.core.domain.model

/**
 * Represents the current state of the game
 */
enum class GameState {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER,
    LEVEL_COMPLETE,
    SETTINGS
}

/**
 * Represents the difficulty level of the game
 */
enum class DifficultyLevel {
    EASY,
    MEDIUM,
    HARD,
    EXPERT
}

/**
 * Represents the control scheme for the game
 */
enum class ControlScheme {
    TOUCH,          // Current touch-based control
    SENSOR,         // Accelerometer/gyroscope control
    BUTTONS         // Two buttons on sides of screen
}
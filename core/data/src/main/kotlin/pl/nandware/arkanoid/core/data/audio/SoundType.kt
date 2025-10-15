package pl.nandware.arkanoid.core.data.audio

/**
 * Typy dźwięków w grze Arkanoid
 */
enum class SoundType {
    // Efekty uderzeń w cegły
    BRICK_HIT,
    BRICK_STRONG_HIT,
    BRICK_UNBREAKABLE_HIT,
    BRICK_BONUS_HIT,
    
    // Efekty piłki
    PADDLE_HIT,
    WALL_HIT,
    BALL_LOST,
    
    // Efekty gry
    GAME_OVER,
    LEVEL_UP,
    POWER_UP
}

/**
 * Typy muzyki tła
 */
enum class MusicType {
    MENU,
    GAMEPLAY
}

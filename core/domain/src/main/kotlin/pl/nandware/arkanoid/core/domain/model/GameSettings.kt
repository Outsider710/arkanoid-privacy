package pl.nandware.arkanoid.core.domain.model

/**
 * Represents user game settings
 */
data class GameSettings(
    val audioEnabled: Boolean = true,
    val musicVolume: Float = 0.7f,
    val soundEffectsVolume: Float = 0.8f,
    val hapticFeedbackEnabled: Boolean = true,
    val controlScheme: ControlScheme = ControlScheme.TOUCH,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val theme: String = "retro",
    val language: String = "en",
    val showFPS: Boolean = false,
    val autoSave: Boolean = true
)

/**
 * Represents audio settings
 */
data class AudioSettings(
    val masterVolume: Float = 1.0f,
    val musicVolume: Float = 0.7f,
    val soundEffectsVolume: Float = 0.8f,
    val uiSoundsVolume: Float = 0.6f,
    val audioFocusEnabled: Boolean = true
)

/**
 * Represents input settings
 */
data class InputSettings(
    val controlScheme: ControlScheme = ControlScheme.TOUCH,
    val touchSensitivity: Float = 1.0f,
    val sensorSensitivity: Float = 1.0f,
    val hapticFeedbackEnabled: Boolean = true,
    val vibrationIntensity: Float = 1.0f
)

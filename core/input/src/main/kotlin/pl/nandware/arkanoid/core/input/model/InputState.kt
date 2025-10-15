package pl.nandware.arkanoid.core.input.model

import pl.nandware.arkanoid.core.domain.model.ControlScheme

/**
 * Represents the current input state
 */
data class InputState(
    val controlScheme: ControlScheme,
    val isTouching: Boolean = false,
    val touchX: Float = 0f,
    val touchY: Float = 0f,
    val sensorX: Float = 0f,
    val sensorY: Float = 0f,
    val sensorZ: Float = 0f,
    val leftButtonPressed: Boolean = false,
    val rightButtonPressed: Boolean = false,
    val sensitivity: Float = 1.0f
)

/**
 * Input configuration
 */
data class InputConfig(
    val controlScheme: ControlScheme,
    val touchSensitivity: Float = 1.0f,
    val sensorSensitivity: Float = 1.0f,
    val hapticEnabled: Boolean = true,
    val vibrationIntensity: Float = 1.0f,
    val deadZone: Float = 0.1f, // Dead zone for sensors
    val gestureThreshold: Float = 50f, // Minimum distance for swipe gestures
    val longPressDuration: Long = 500L // Duration for long press in ms
)

package pl.nandware.arkanoid.core.input.model

/**
 * Represents an input event
 */
sealed class InputEvent {
    data class TouchDown(val x: Float, val y: Float, val timestamp: Long = System.currentTimeMillis()) : InputEvent()
    data class TouchMove(val x: Float, val y: Float, val timestamp: Long = System.currentTimeMillis()) : InputEvent()
    data class TouchUp(val x: Float, val y: Float, val timestamp: Long = System.currentTimeMillis()) : InputEvent()
    
    data class SensorChanged(
        val x: Float, 
        val y: Float, 
        val z: Float, 
        val timestamp: Long = System.currentTimeMillis()
    ) : InputEvent()
    
    data class ButtonPressed(val button: InputButton, val timestamp: Long = System.currentTimeMillis()) : InputEvent()
    data class ButtonReleased(val button: InputButton, val timestamp: Long = System.currentTimeMillis()) : InputEvent()
}

/**
 * Input buttons
 */
enum class InputButton {
    LEFT,
    RIGHT,
    PAUSE,
    FIRE
}

/**
 * Input gesture
 */
data class InputGesture(
    val type: GestureType,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val duration: Long,
    val velocity: Float = 0f
)

/**
 * Types of gestures
 */
enum class GestureType {
    TAP,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    SWIPE_UP,
    SWIPE_DOWN,
    LONG_PRESS,
    DRAG
}

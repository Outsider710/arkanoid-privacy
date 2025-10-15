package pl.nandware.arkanoid.core.input.manager

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pl.nandware.arkanoid.core.domain.model.ControlScheme
import pl.nandware.arkanoid.core.domain.model.HapticType
import pl.nandware.arkanoid.core.input.model.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central input manager for the game
 */
@Singleton
class InputManager @Inject constructor(
    private val context: Context
) : SensorEventListener {
    
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    
    // Sensors
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    
    // State
    private val _inputState = MutableStateFlow(InputState(ControlScheme.TOUCH))
    val inputState: StateFlow<InputState> = _inputState.asStateFlow()
    
    private val _inputConfig = MutableStateFlow(InputConfig())
    val inputConfig: StateFlow<InputConfig> = _inputConfig.asStateFlow()
    
    // Input tracking
    private var touchStartTime = 0L
    private var touchStartX = 0f
    private var touchStartY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    
    // Gesture detection
    private val gestureListeners = mutableListOf<(InputGesture) -> Unit>()
    
    init {
        initializeSensors()
    }
    
    private fun initializeSensors() {
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    }
    
    // Touch Input
    fun onTouchDown(x: Float, y: Float) {
        if (_inputState.value.controlScheme != ControlScheme.TOUCH) return
        
        touchStartTime = System.currentTimeMillis()
        touchStartX = x
        touchStartY = y
        lastTouchX = x
        lastTouchY = y
        
        _inputState.value = _inputState.value.copy(
            isTouching = true,
            touchX = x,
            touchY = y
        )
        
        triggerHapticFeedback(HapticType.LIGHT)
    }
    
    fun onTouchMove(x: Float, y: Float) {
        if (_inputState.value.controlScheme != ControlScheme.TOUCH) return
        if (!_inputState.value.isTouching) return
        
        lastTouchX = x
        lastTouchY = y
        
        _inputState.value = _inputState.value.copy(
            touchX = x,
            touchY = y
        )
        
        // Detect drag gesture
        val distance = kotlin.math.sqrt(
            (x - touchStartX) * (x - touchStartX) + 
            (y - touchStartY) * (y - touchStartY)
        )
        
        if (distance > _inputConfig.value.gestureThreshold) {
            val gesture = InputGesture(
                type = GestureType.DRAG,
                startX = touchStartX,
                startY = touchStartY,
                endX = x,
                endY = y,
                duration = System.currentTimeMillis() - touchStartTime
            )
            notifyGestureListeners(gesture)
        }
    }
    
    fun onTouchUp(x: Float, y: Float) {
        if (_inputState.value.controlScheme != ControlScheme.TOUCH) return
        
        val duration = System.currentTimeMillis() - touchStartTime
        val distance = kotlin.math.sqrt(
            (x - touchStartX) * (x - touchStartX) + 
            (y - touchStartY) * (y - touchStartY)
        )
        
        // Detect gesture type
        val gestureType = when {
            duration > _inputConfig.value.longPressDuration -> GestureType.LONG_PRESS
            distance > _inputConfig.value.gestureThreshold -> {
                val deltaX = x - touchStartX
                val deltaY = y - touchStartY
                when {
                    kotlin.math.abs(deltaX) > kotlin.math.abs(deltaY) -> {
                        if (deltaX > 0) GestureType.SWIPE_RIGHT else GestureType.SWIPE_LEFT
                    }
                    else -> {
                        if (deltaY > 0) GestureType.SWIPE_DOWN else GestureType.SWIPE_UP
                    }
                }
            }
            else -> GestureType.TAP
        }
        
        val gesture = InputGesture(
            type = gestureType,
            startX = touchStartX,
            startY = touchStartY,
            endX = x,
            endY = y,
            duration = duration,
            velocity = distance / duration.toFloat()
        )
        
        notifyGestureListeners(gesture)
        
        _inputState.value = _inputState.value.copy(
            isTouching = false,
            touchX = 0f,
            touchY = 0f
        )
    }
    
    // Sensor Input
    override fun onSensorChanged(event: SensorEvent?) {
        if (_inputState.value.controlScheme != ControlScheme.SENSOR) return
        if (event == null) return
        
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val sensitivity = _inputConfig.value.sensorSensitivity
                val x = event.values[0] * sensitivity
                val y = event.values[1] * sensitivity
                val z = event.values[2] * sensitivity
                
                // Apply dead zone
                val deadZone = _inputConfig.value.deadZone
                val adjustedX = if (kotlin.math.abs(x) < deadZone) 0f else x
                val adjustedY = if (kotlin.math.abs(y) < deadZone) 0f else y
                val adjustedZ = if (kotlin.math.abs(z) < deadZone) 0f else z
                
                _inputState.value = _inputState.value.copy(
                    sensorX = adjustedX,
                    sensorY = adjustedY,
                    sensorZ = adjustedZ
                )
            }
            Sensor.TYPE_GYROSCOPE -> {
                // Handle gyroscope data if needed
            }
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Handle accuracy changes if needed
    }
    
    // Button Input
    fun onButtonPressed(button: InputButton) {
        when (button) {
            InputButton.LEFT -> {
                _inputState.value = _inputState.value.copy(leftButtonPressed = true)
            }
            InputButton.RIGHT -> {
                _inputState.value = _inputState.value.copy(rightButtonPressed = true)
            }
            else -> {
                // Handle other buttons
            }
        }
        
        triggerHapticFeedback(HapticType.MEDIUM)
    }
    
    fun onButtonReleased(button: InputButton) {
        when (button) {
            InputButton.LEFT -> {
                _inputState.value = _inputState.value.copy(leftButtonPressed = false)
            }
            InputButton.RIGHT -> {
                _inputState.value = _inputState.value.copy(rightButtonPressed = false)
            }
            else -> {
                // Handle other buttons
            }
        }
    }
    
    // Control Scheme
    fun setControlScheme(scheme: ControlScheme) {
        _inputState.value = _inputState.value.copy(controlScheme = scheme)
        _inputConfig.value = _inputConfig.value.copy(controlScheme = scheme)
        
        when (scheme) {
            ControlScheme.SENSOR -> {
                startSensorListening()
            }
            else -> {
                stopSensorListening()
            }
        }
    }
    
    private fun startSensorListening() {
        accelerometer?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        gyroscope?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }
    
    private fun stopSensorListening() {
        sensorManager.unregisterListener(this)
    }
    
    // Sensitivity
    fun setTouchSensitivity(sensitivity: Float) {
        _inputConfig.value = _inputConfig.value.copy(touchSensitivity = sensitivity)
        _inputState.value = _inputState.value.copy(sensitivity = sensitivity)
    }
    
    fun setSensorSensitivity(sensitivity: Float) {
        _inputConfig.value = _inputConfig.value.copy(sensorSensitivity = sensitivity)
    }
    
    // Haptic Feedback
    fun triggerHapticFeedback(type: HapticType) {
        if (!_inputConfig.value.hapticEnabled) return
        
        val intensity = _inputConfig.value.vibrationIntensity
        val duration = when (type) {
            HapticType.LIGHT -> (50 * intensity).toLong()
            HapticType.MEDIUM -> (100 * intensity).toLong()
            HapticType.HEAVY -> (200 * intensity).toLong()
            HapticType.SUCCESS -> (150 * intensity).toLong()
            HapticType.ERROR -> (300 * intensity).toLong()
            HapticType.IMPACT -> (250 * intensity).toLong()
        }
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val effect = VibrationEffect.createOneShot(duration, (255 * intensity).toInt())
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    }
    
    fun setHapticEnabled(enabled: Boolean) {
        _inputConfig.value = _inputConfig.value.copy(hapticEnabled = enabled)
    }
    
    // Gesture Listeners
    fun addGestureListener(listener: (InputGesture) -> Unit) {
        gestureListeners.add(listener)
    }
    
    fun removeGestureListener(listener: (InputGesture) -> Unit) {
        gestureListeners.remove(listener)
    }
    
    private fun notifyGestureListeners(gesture: InputGesture) {
        gestureListeners.forEach { it(gesture) }
    }
    
    // Cleanup
    fun release() {
        stopSensorListening()
        gestureListeners.clear()
    }
}

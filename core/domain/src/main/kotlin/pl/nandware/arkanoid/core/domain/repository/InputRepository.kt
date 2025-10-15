package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.ControlScheme
import pl.nandware.arkanoid.core.domain.model.InputSettings

/**
 * Repository for input-related operations
 */
interface InputRepository {
    
    // Input Settings
    suspend fun saveInputSettings(settings: InputSettings)
    suspend fun getInputSettings(): Flow<InputSettings>
    
    // Control Scheme
    suspend fun setControlScheme(scheme: ControlScheme)
    suspend fun getCurrentControlScheme(): Flow<ControlScheme>
    
    // Touch Input
    suspend fun onTouchDown(x: Float, y: Float)
    suspend fun onTouchMove(x: Float, y: Float)
    suspend fun onTouchUp(x: Float, y: Float)
    
    // Sensor Input
    suspend fun onAccelerometerChanged(x: Float, y: Float, z: Float)
    suspend fun onGyroscopeChanged(x: Float, y: Float, z: Float)
    
    // Button Input
    suspend fun onLeftButtonPressed()
    suspend fun onRightButtonPressed()
    suspend fun onLeftButtonReleased()
    suspend fun onRightButtonReleased()
    
    // Haptic Feedback
    suspend fun triggerHapticFeedback(type: HapticType)
    suspend fun setHapticEnabled(enabled: Boolean)
    suspend fun isHapticEnabled(): Flow<Boolean>
    
    // Input Sensitivity
    suspend fun setTouchSensitivity(sensitivity: Float)
    suspend fun setSensorSensitivity(sensitivity: Float)
    suspend fun getTouchSensitivity(): Flow<Float>
    suspend fun getSensorSensitivity(): Flow<Float>
}

/**
 * Types of haptic feedback
 */
enum class HapticType {
    LIGHT,      // Light vibration
    MEDIUM,     // Medium vibration
    HEAVY,      // Heavy vibration
    SUCCESS,    // Success feedback
    ERROR,      // Error feedback
    IMPACT      // Impact feedback
}

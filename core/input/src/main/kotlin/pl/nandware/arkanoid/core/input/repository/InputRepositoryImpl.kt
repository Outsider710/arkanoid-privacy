package pl.nandware.arkanoid.core.input.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.ControlScheme
import pl.nandware.arkanoid.core.domain.model.HapticType
import pl.nandware.arkanoid.core.domain.model.InputSettings
import pl.nandware.arkanoid.core.domain.repository.InputRepository
import pl.nandware.arkanoid.core.input.manager.InputManager
import pl.nandware.arkanoid.core.input.model.InputButton
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of InputRepository
 */
@Singleton
class InputRepositoryImpl @Inject constructor(
    private val inputManager: InputManager
) : InputRepository {
    
    override suspend fun saveInputSettings(settings: InputSettings) {
        inputManager.setControlScheme(settings.controlScheme)
        inputManager.setTouchSensitivity(settings.touchSensitivity)
        inputManager.setSensorSensitivity(settings.sensorSensitivity)
        inputManager.setHapticEnabled(settings.hapticFeedbackEnabled)
    }
    
    override fun getInputSettings(): Flow<InputSettings> {
        return inputManager.inputConfig.map { config ->
            InputSettings(
                controlScheme = config.controlScheme,
                touchSensitivity = config.touchSensitivity,
                sensorSensitivity = config.sensorSensitivity,
                hapticFeedbackEnabled = config.hapticEnabled,
                vibrationIntensity = config.vibrationIntensity
            )
        }
    }
    
    override suspend fun setControlScheme(scheme: ControlScheme) {
        inputManager.setControlScheme(scheme)
    }
    
    override fun getCurrentControlScheme(): Flow<ControlScheme> {
        return inputManager.inputState.map { it.controlScheme }
    }
    
    override suspend fun onTouchDown(x: Float, y: Float) {
        inputManager.onTouchDown(x, y)
    }
    
    override suspend fun onTouchMove(x: Float, y: Float) {
        inputManager.onTouchMove(x, y)
    }
    
    override suspend fun onTouchUp(x: Float, y: Float) {
        inputManager.onTouchUp(x, y)
    }
    
    override suspend fun onAccelerometerChanged(x: Float, y: Float, z: Float) {
        // InputManager handles this through SensorEventListener
    }
    
    override suspend fun onGyroscopeChanged(x: Float, y: Float, z: Float) {
        // InputManager handles this through SensorEventListener
    }
    
    override suspend fun onLeftButtonPressed() {
        inputManager.onButtonPressed(InputButton.LEFT)
    }
    
    override suspend fun onRightButtonPressed() {
        inputManager.onButtonPressed(InputButton.RIGHT)
    }
    
    override suspend fun onLeftButtonReleased() {
        inputManager.onButtonReleased(InputButton.LEFT)
    }
    
    override suspend fun onRightButtonReleased() {
        inputManager.onButtonReleased(InputButton.RIGHT)
    }
    
    override suspend fun triggerHapticFeedback(type: HapticType) {
        inputManager.triggerHapticFeedback(type)
    }
    
    override suspend fun setHapticEnabled(enabled: Boolean) {
        inputManager.setHapticEnabled(enabled)
    }
    
    override fun isHapticEnabled(): Flow<Boolean> {
        return inputManager.inputConfig.map { it.hapticEnabled }
    }
    
    override suspend fun setTouchSensitivity(sensitivity: Float) {
        inputManager.setTouchSensitivity(sensitivity)
    }
    
    override suspend fun setSensorSensitivity(sensitivity: Float) {
        inputManager.setSensorSensitivity(sensitivity)
    }
    
    override fun getTouchSensitivity(): Flow<Float> {
        return inputManager.inputConfig.map { it.touchSensitivity }
    }
    
    override fun getSensorSensitivity(): Flow<Float> {
        return inputManager.inputConfig.map { it.sensorSensitivity }
    }
}

// Extension function to map flows
private fun <T, R> Flow<T>.map(transform: (T) -> R): Flow<R> {
    return kotlinx.coroutines.flow.map(this, transform)
}

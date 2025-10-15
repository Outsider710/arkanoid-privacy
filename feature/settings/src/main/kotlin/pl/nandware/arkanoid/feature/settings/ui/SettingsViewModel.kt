package pl.nandware.arkanoid.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import pl.nandware.arkanoid.core.domain.model.*
import pl.nandware.arkanoid.core.domain.repository.GameRepository
import pl.nandware.arkanoid.core.domain.repository.AudioRepository
import pl.nandware.arkanoid.core.domain.repository.InputRepository
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val audioRepository: AudioRepository,
    private val inputRepository: InputRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                gameRepository.getGameSettings(),
                gameRepository.getAudioSettings(),
                gameRepository.getInputSettings()
            ) { gameSettings, audioSettings, inputSettings ->
                SettingsUiState(
                    gameSettings = gameSettings,
                    audioSettings = audioSettings,
                    inputSettings = inputSettings,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    fun setAudioEnabled(enabled: Boolean) {
        viewModelScope.launch {
            audioRepository.setAudioEnabled(enabled)
        }
    }
    
    fun setMusicVolume(volume: Float) {
        viewModelScope.launch {
            audioRepository.setMusicVolume(volume)
        }
    }
    
    fun setSoundEffectsVolume(volume: Float) {
        viewModelScope.launch {
            audioRepository.setSoundEffectsVolume(volume)
        }
    }
    
    fun setUISoundsVolume(volume: Float) {
        viewModelScope.launch {
            audioRepository.setUISoundsVolume(volume)
        }
    }
    
    fun setControlScheme(scheme: ControlScheme) {
        viewModelScope.launch {
            inputRepository.setControlScheme(scheme)
        }
    }
    
    fun setTouchSensitivity(sensitivity: Float) {
        viewModelScope.launch {
            inputRepository.setTouchSensitivity(sensitivity)
        }
    }
    
    fun setSensorSensitivity(sensitivity: Float) {
        viewModelScope.launch {
            inputRepository.setSensorSensitivity(sensitivity)
        }
    }
    
    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            inputRepository.setHapticEnabled(enabled)
        }
    }
    
    fun setVibrationIntensity(intensity: Float) {
        viewModelScope.launch {
            // This would be implemented in the input repository
        }
    }
    
    fun setDifficulty(difficulty: DifficultyLevel) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.gameSettings
            val updatedSettings = currentSettings.copy(difficulty = difficulty)
            gameRepository.saveGameSettings(updatedSettings)
        }
    }
    
    fun setTheme(theme: String) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.gameSettings
            val updatedSettings = currentSettings.copy(theme = theme)
            gameRepository.saveGameSettings(updatedSettings)
        }
    }
    
    fun setLanguage(language: String) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.gameSettings
            val updatedSettings = currentSettings.copy(language = language)
            gameRepository.saveGameSettings(updatedSettings)
        }
    }
    
    fun setShowFPS(showFPS: Boolean) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.gameSettings
            val updatedSettings = currentSettings.copy(showFPS = showFPS)
            gameRepository.saveGameSettings(updatedSettings)
        }
    }
    
    fun setAutoSave(autoSave: Boolean) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.gameSettings
            val updatedSettings = currentSettings.copy(autoSave = autoSave)
            gameRepository.saveGameSettings(updatedSettings)
        }
    }
    
    fun resetSettings() {
        viewModelScope.launch {
            val defaultGameSettings = GameSettings()
            val defaultAudioSettings = AudioSettings()
            val defaultInputSettings = InputSettings()
            
            gameRepository.saveGameSettings(defaultGameSettings)
            gameRepository.saveAudioSettings(defaultAudioSettings)
            gameRepository.saveInputSettings(defaultInputSettings)
        }
    }
    
    fun resetProgress() {
        viewModelScope.launch {
            // This would reset all game progress
            // Implementation would depend on the specific requirements
        }
    }
}

data class SettingsUiState(
    val gameSettings: GameSettings = GameSettings(),
    val audioSettings: AudioSettings = AudioSettings(),
    val inputSettings: InputSettings = InputSettings(),
    val isLoading: Boolean = true
)

package pl.nandware.arkanoid.feature.settings.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import pl.nandware.arkanoid.core.presentation.components.RetroCard
import pl.nandware.arkanoid.core.presentation.components.RetroButton
import pl.nandware.arkanoid.core.presentation.components.RetroButtonVariant
import pl.nandware.arkanoid.core.presentation.components.RetroButtonSize

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            
            RetroButton(
                text = "Back",
                onClick = onBackClick,
                variant = RetroButtonVariant.SECONDARY,
                size = RetroButtonSize.SMALL
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Audio Settings
            item {
                AudioSettingsSection(
                    audioSettings = uiState.audioSettings,
                    onAudioEnabledChange = viewModel::setAudioEnabled,
                    onMusicVolumeChange = viewModel::setMusicVolume,
                    onSoundEffectsVolumeChange = viewModel::setSoundEffectsVolume,
                    onUISoundsVolumeChange = viewModel::setUISoundsVolume
                )
            }
            
            // Input Settings
            item {
                InputSettingsSection(
                    inputSettings = uiState.inputSettings,
                    onControlSchemeChange = viewModel::setControlScheme,
                    onTouchSensitivityChange = viewModel::setTouchSensitivity,
                    onSensorSensitivityChange = viewModel::setSensorSensitivity,
                    onHapticEnabledChange = viewModel::setHapticEnabled,
                    onVibrationIntensityChange = viewModel::setVibrationIntensity
                )
            }
            
            // Game Settings
            item {
                GameSettingsSection(
                    gameSettings = uiState.gameSettings,
                    onDifficultyChange = viewModel::setDifficulty,
                    onThemeChange = viewModel::setTheme,
                    onLanguageChange = viewModel::setLanguage,
                    onShowFPSChange = viewModel::setShowFPS,
                    onAutoSaveChange = viewModel::setAutoSave
                )
            }
            
            // Reset Settings
            item {
                ResetSettingsSection(
                    onResetSettings = viewModel::resetSettings,
                    onResetProgress = viewModel::resetProgress
                )
            }
        }
    }
}

@Composable
private fun AudioSettingsSection(
    audioSettings: pl.nandware.arkanoid.core.domain.model.AudioSettings,
    onAudioEnabledChange: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSoundEffectsVolumeChange: (Float) -> Unit,
    onUISoundsVolumeChange: (Float) -> Unit
) {
    RetroCard(
        modifier = Modifier.fillMaxWidth(),
        variant = pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.PRIMARY
    ) {
        Column {
            Text(
                text = "Audio Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Audio Enabled
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Audio Enabled",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = audioSettings.audioFocusEnabled,
                    onCheckedChange = onAudioEnabledChange
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Master Volume
            VolumeSlider(
                label = "Master Volume",
                value = audioSettings.masterVolume,
                onValueChange = onMusicVolumeChange
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Music Volume
            VolumeSlider(
                label = "Music Volume",
                value = audioSettings.musicVolume,
                onValueChange = onMusicVolumeChange
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Sound Effects Volume
            VolumeSlider(
                label = "Sound Effects Volume",
                value = audioSettings.soundEffectsVolume,
                onValueChange = onSoundEffectsVolumeChange
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // UI Sounds Volume
            VolumeSlider(
                label = "UI Sounds Volume",
                value = audioSettings.uiSoundsVolume,
                onValueChange = onUISoundsVolumeChange
            )
        }
    }
}

@Composable
private fun InputSettingsSection(
    inputSettings: pl.nandware.arkanoid.core.domain.model.InputSettings,
    onControlSchemeChange: (pl.nandware.arkanoid.core.domain.model.ControlScheme) -> Unit,
    onTouchSensitivityChange: (Float) -> Unit,
    onSensorSensitivityChange: (Float) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onVibrationIntensityChange: (Float) -> Unit
) {
    RetroCard(
        modifier = Modifier.fillMaxWidth(),
        variant = pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.SECONDARY
    ) {
        Column {
            Text(
                text = "Input Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Control Scheme
            Text(
                text = "Control Scheme",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            pl.nandware.arkanoid.core.domain.model.ControlScheme.values().forEach { scheme ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = inputSettings.controlScheme == scheme,
                        onClick = { onControlSchemeChange(scheme) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (scheme) {
                            pl.nandware.arkanoid.core.domain.model.ControlScheme.TOUCH -> "Touch Control"
                            pl.nandware.arkanoid.core.domain.model.ControlScheme.SENSOR -> "Tilt Control"
                            pl.nandware.arkanoid.core.domain.model.ControlScheme.BUTTONS -> "Button Control"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Touch Sensitivity
            SensitivitySlider(
                label = "Touch Sensitivity",
                value = inputSettings.touchSensitivity,
                onValueChange = onTouchSensitivityChange
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Sensor Sensitivity
            SensitivitySlider(
                label = "Tilt Sensitivity",
                value = inputSettings.sensorSensitivity,
                onValueChange = onSensorSensitivityChange
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Haptic Feedback
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Haptic Feedback",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = inputSettings.hapticFeedbackEnabled,
                    onCheckedChange = onHapticEnabledChange
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Vibration Intensity
            SensitivitySlider(
                label = "Vibration Intensity",
                value = inputSettings.vibrationIntensity,
                onValueChange = onVibrationIntensityChange
            )
        }
    }
}

@Composable
private fun GameSettingsSection(
    gameSettings: pl.nandware.arkanoid.core.domain.model.GameSettings,
    onDifficultyChange: (pl.nandware.arkanoid.core.domain.model.DifficultyLevel) -> Unit,
    onThemeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onShowFPSChange: (Boolean) -> Unit,
    onAutoSaveChange: (Boolean) -> Unit
) {
    RetroCard(
        modifier = Modifier.fillMaxWidth(),
        variant = pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.DEFAULT
    ) {
        Column {
            Text(
                text = "Game Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Difficulty
            Text(
                text = "Difficulty",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            pl.nandware.arkanoid.core.domain.model.DifficultyLevel.values().forEach { difficulty ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = gameSettings.difficulty == difficulty,
                        onClick = { onDifficultyChange(difficulty) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = difficulty.name,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Theme
            Text(
                text = "Theme",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val themes = listOf("retro", "dark", "light", "neon")
            themes.forEach { theme ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = gameSettings.theme == theme,
                        onClick = { onThemeChange(theme) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = theme.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Language
            Text(
                text = "Language",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val languages = listOf("en", "pl", "de", "fr", "es")
            val languageNames = listOf("English", "Polski", "Deutsch", "Français", "Español")
            
            languages.forEachIndexed { index, lang ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = gameSettings.language == lang,
                        onClick = { onLanguageChange(lang) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = languageNames[index],
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Show FPS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Show FPS",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = gameSettings.showFPS,
                    onCheckedChange = onShowFPSChange
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Auto Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto Save",
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = gameSettings.autoSave,
                    onCheckedChange = onAutoSaveChange
                )
            }
        }
    }
}

@Composable
private fun ResetSettingsSection(
    onResetSettings: () -> Unit,
    onResetProgress: () -> Unit
) {
    RetroCard(
        modifier = Modifier.fillMaxWidth(),
        variant = pl.nandware.arkanoid.core.presentation.components.RetroCardVariant.DANGER
    ) {
        Column {
            Text(
                text = "Reset",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Reset your settings and progress",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RetroButton(
                    text = "Reset Settings",
                    onClick = onResetSettings,
                    variant = RetroButtonVariant.DANGER,
                    size = RetroButtonSize.MEDIUM,
                    modifier = Modifier.weight(1f)
                )
                
                RetroButton(
                    text = "Reset Progress",
                    onClick = onResetProgress,
                    variant = RetroButtonVariant.DANGER,
                    size = RetroButtonSize.MEDIUM,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VolumeSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SensitivitySlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.1f..2f,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

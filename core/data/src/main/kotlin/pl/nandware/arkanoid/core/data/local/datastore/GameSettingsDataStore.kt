package pl.nandware.arkanoid.core.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.nandware.arkanoid.core.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore manager for game settings
 */
@Singleton
class GameSettingsDataStore @Inject constructor(
    private val context: Context
) {
    
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "game_settings")
    
    companion object {
        private val AUDIO_ENABLED = booleanPreferencesKey("audio_enabled")
        private val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        private val SOUND_EFFECTS_VOLUME = floatPreferencesKey("sound_effects_volume")
        private val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        private val CONTROL_SCHEME = stringPreferencesKey("control_scheme")
        private val DIFFICULTY = stringPreferencesKey("difficulty")
        private val THEME = stringPreferencesKey("theme")
        private val LANGUAGE = stringPreferencesKey("language")
        private val SHOW_FPS = booleanPreferencesKey("show_fps")
        private val AUTO_SAVE = booleanPreferencesKey("auto_save")
    }
    
    val gameSettings: Flow<GameSettings> = context.dataStore.data.map { preferences ->
        GameSettings(
            audioEnabled = preferences[AUDIO_ENABLED] ?: true,
            musicVolume = preferences[MUSIC_VOLUME] ?: 0.7f,
            soundEffectsVolume = preferences[SOUND_EFFECTS_VOLUME] ?: 0.8f,
            hapticFeedbackEnabled = preferences[HAPTIC_FEEDBACK_ENABLED] ?: true,
            controlScheme = ControlScheme.valueOf(preferences[CONTROL_SCHEME] ?: "TOUCH"),
            difficulty = DifficultyLevel.valueOf(preferences[DIFFICULTY] ?: "MEDIUM"),
            theme = preferences[THEME] ?: "retro",
            language = preferences[LANGUAGE] ?: "en",
            showFPS = preferences[SHOW_FPS] ?: false,
            autoSave = preferences[AUTO_SAVE] ?: true
        )
    }
    
    suspend fun saveGameSettings(settings: GameSettings) {
        context.dataStore.edit { preferences ->
            preferences[AUDIO_ENABLED] = settings.audioEnabled
            preferences[MUSIC_VOLUME] = settings.musicVolume
            preferences[SOUND_EFFECTS_VOLUME] = settings.soundEffectsVolume
            preferences[HAPTIC_FEEDBACK_ENABLED] = settings.hapticFeedbackEnabled
            preferences[CONTROL_SCHEME] = settings.controlScheme.name
            preferences[DIFFICULTY] = settings.difficulty.name
            preferences[THEME] = settings.theme
            preferences[LANGUAGE] = settings.language
            preferences[SHOW_FPS] = settings.showFPS
            preferences[AUTO_SAVE] = settings.autoSave
        }
    }
    
    val audioSettings: Flow<AudioSettings> = context.dataStore.data.map { preferences ->
        AudioSettings(
            masterVolume = preferences[MUSIC_VOLUME] ?: 1.0f,
            musicVolume = preferences[MUSIC_VOLUME] ?: 0.7f,
            soundEffectsVolume = preferences[SOUND_EFFECTS_VOLUME] ?: 0.8f,
            uiSoundsVolume = preferences[SOUND_EFFECTS_VOLUME] ?: 0.6f,
            audioFocusEnabled = preferences[AUDIO_ENABLED] ?: true
        )
    }
    
    suspend fun saveAudioSettings(settings: AudioSettings) {
        context.dataStore.edit { preferences ->
            preferences[MUSIC_VOLUME] = settings.musicVolume
            preferences[SOUND_EFFECTS_VOLUME] = settings.soundEffectsVolume
            preferences[AUDIO_ENABLED] = settings.audioFocusEnabled
        }
    }
    
    val inputSettings: Flow<InputSettings> = context.dataStore.data.map { preferences ->
        InputSettings(
            controlScheme = ControlScheme.valueOf(preferences[CONTROL_SCHEME] ?: "TOUCH"),
            touchSensitivity = 1.0f, // TODO: Add to preferences
            sensorSensitivity = 1.0f, // TODO: Add to preferences
            hapticFeedbackEnabled = preferences[HAPTIC_FEEDBACK_ENABLED] ?: true,
            vibrationIntensity = 1.0f // TODO: Add to preferences
        )
    }
    
    suspend fun saveInputSettings(settings: InputSettings) {
        context.dataStore.edit { preferences ->
            preferences[CONTROL_SCHEME] = settings.controlScheme.name
            preferences[HAPTIC_FEEDBACK_ENABLED] = settings.hapticFeedbackEnabled
        }
    }
}

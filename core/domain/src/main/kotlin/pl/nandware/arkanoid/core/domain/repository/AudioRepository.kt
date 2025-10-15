package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.AudioSettings

/**
 * Repository for audio-related operations
 */
interface AudioRepository {
    
    // Audio Settings
    suspend fun saveAudioSettings(settings: AudioSettings)
    suspend fun getAudioSettings(): Flow<AudioSettings>
    
    // Audio Control
    suspend fun playBackgroundMusic(musicId: String)
    suspend fun stopBackgroundMusic()
    suspend fun pauseBackgroundMusic()
    suspend fun resumeBackgroundMusic()
    
    suspend fun playSoundEffect(soundId: String)
    suspend fun stopAllSoundEffects()
    
    // Audio Focus
    suspend fun requestAudioFocus(): Boolean
    suspend fun abandonAudioFocus()
    
    // Volume Control
    suspend fun setMasterVolume(volume: Float)
    suspend fun setMusicVolume(volume: Float)
    suspend fun setSoundEffectsVolume(volume: Float)
    suspend fun setUISoundsVolume(volume: Float)
    
    // Audio State
    suspend fun isAudioEnabled(): Flow<Boolean>
    suspend fun setAudioEnabled(enabled: Boolean)
}

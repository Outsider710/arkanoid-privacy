package pl.nandware.arkanoid.core.audio.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.audio.manager.AudioManager
import pl.nandware.arkanoid.core.audio.model.AudioTrack
import pl.nandware.arkanoid.core.audio.model.SoundEffect
import pl.nandware.arkanoid.core.domain.model.AudioSettings
import pl.nandware.arkanoid.core.domain.repository.AudioRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AudioRepository
 */
@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val audioManager: AudioManager
) : AudioRepository {
    
    override suspend fun saveAudioSettings(settings: AudioSettings) {
        audioManager.setMasterVolume(settings.masterVolume)
        audioManager.setMusicVolume(settings.musicVolume)
        audioManager.setSoundEffectsVolume(settings.soundEffectsVolume)
    }
    
    override fun getAudioSettings(): Flow<AudioSettings> {
        return audioManager.masterVolume.combine(audioManager.musicVolume) { master, music ->
            AudioSettings(
                masterVolume = master,
                musicVolume = music,
                soundEffectsVolume = audioManager.soundEffectsVolume.value,
                uiSoundsVolume = audioManager.soundEffectsVolume.value,
                audioFocusEnabled = audioManager.isAudioEnabled.value
            )
        }
    }
    
    override suspend fun playBackgroundMusic(musicId: String) {
        // TODO: Load music track from resources or generated files
        val track = AudioTrack(
            id = musicId,
            name = "Background Music",
            filePath = "", // Will be set by audio generator
            duration = 30000, // 30 seconds
            category = pl.nandware.arkanoid.core.audio.model.AudioCategory.MUSIC,
            isLooping = true
        )
        audioManager.playBackgroundMusic(track)
    }
    
    override suspend fun stopBackgroundMusic() {
        audioManager.stopBackgroundMusic()
    }
    
    override suspend fun pauseBackgroundMusic() {
        audioManager.pauseBackgroundMusic()
    }
    
    override suspend fun resumeBackgroundMusic() {
        audioManager.resumeBackgroundMusic()
    }
    
    override suspend fun playSoundEffect(soundId: String) {
        // TODO: Load sound effect from resources or generated files
        val soundEffect = SoundEffect(
            id = soundId,
            name = "Sound Effect",
            filePath = "", // Will be set by audio generator
            category = pl.nandware.arkanoid.core.audio.model.SoundEffectCategory.GAME
        )
        audioManager.playSoundEffect(soundEffect)
    }
    
    override suspend fun stopAllSoundEffects() {
        audioManager.stopAllSoundEffects()
    }
    
    override suspend fun requestAudioFocus(): Boolean {
        return audioManager.requestAudioFocus()
    }
    
    override suspend fun abandonAudioFocus() {
        audioManager.abandonAudioFocus()
    }
    
    override suspend fun setMasterVolume(volume: Float) {
        audioManager.setMasterVolume(volume)
    }
    
    override suspend fun setMusicVolume(volume: Float) {
        audioManager.setMusicVolume(volume)
    }
    
    override suspend fun setSoundEffectsVolume(volume: Float) {
        audioManager.setSoundEffectsVolume(volume)
    }
    
    override suspend fun setUISoundsVolume(volume: Float) {
        // For now, UI sounds use the same volume as sound effects
        audioManager.setSoundEffectsVolume(volume)
    }
    
    override fun isAudioEnabled(): Flow<Boolean> {
        return audioManager.isAudioEnabled
    }
    
    override suspend fun setAudioEnabled(enabled: Boolean) {
        audioManager.setAudioEnabled(enabled)
    }
}

// Extension function to combine flows
private fun <T1, T2, R> Flow<T1>.combine(
    other: Flow<T2>,
    transform: (T1, T2) -> R
): Flow<R> {
    return kotlinx.coroutines.flow.combine(this, other, transform)
}

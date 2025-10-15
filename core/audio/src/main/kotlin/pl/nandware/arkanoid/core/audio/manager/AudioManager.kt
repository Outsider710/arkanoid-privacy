package pl.nandware.arkanoid.core.audio.manager

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager as SystemAudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pl.nandware.arkanoid.core.audio.model.AudioTrack
import pl.nandware.arkanoid.core.audio.model.SoundEffect
import pl.nandware.arkanoid.core.audio.model.SoundEffectCategory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central audio manager for the game
 */
@Singleton
class AudioManager @Inject constructor(
    private val context: Context
) {
    
    private val systemAudioManager = context.getSystemService(Context.AUDIO_SERVICE) as SystemAudioManager
    
    // MediaPlayer for background music
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: AudioTrack? = null
    
    // SoundPool for sound effects
    private var soundPool: SoundPool? = null
    private val soundEffectMap = mutableMapOf<String, Int>() // soundId -> soundPoolId
    private val playingSounds = mutableSetOf<Int>() // currently playing sound IDs
    
    // Audio focus
    private var audioFocusRequest: AudioFocusRequest? = null
    private var hasAudioFocus = false
    
    // State
    private val _isAudioEnabled = MutableStateFlow(true)
    val isAudioEnabled: StateFlow<Boolean> = _isAudioEnabled.asStateFlow()
    
    private val _masterVolume = MutableStateFlow(1.0f)
    val masterVolume: StateFlow<Float> = _masterVolume.asStateFlow()
    
    private val _musicVolume = MutableStateFlow(0.7f)
    val musicVolume: StateFlow<Float> = _musicVolume.asStateFlow()
    
    private val _soundEffectsVolume = MutableStateFlow(0.8f)
    val soundEffectsVolume: StateFlow<Float> = _soundEffectsVolume.asStateFlow()
    
    init {
        initializeSoundPool()
    }
    
    private fun initializeSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(audioAttributes)
            .build()
    }
    
    // Audio Focus Management
    suspend fun requestAudioFocus(): Boolean {
        if (hasAudioFocus) return true
        
        val focusRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest.Builder(AudioFocusRequest.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener { focusChange ->
                    when (focusChange) {
                        AudioFocusRequest.AUDIOFOCUS_GAIN -> {
                            resumeAudio()
                        }
                        AudioFocusRequest.AUDIOFOCUS_LOSS -> {
                            pauseAudio()
                        }
                        AudioFocusRequest.AUDIOFOCUS_LOSS_TRANSIENT -> {
                            pauseAudio()
                        }
                        AudioFocusRequest.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                            // Lower volume but keep playing
                            setMasterVolume(0.3f)
                        }
                    }
                }
                .build()
        } else {
            null
        }
        
        audioFocusRequest = focusRequest
        
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            systemAudioManager.requestAudioFocus(focusRequest!!)
        } else {
            @Suppress("DEPRECATION")
            systemAudioManager.requestAudioFocus(
                null,
                AudioAttributes.USAGE_GAME,
                AudioFocusRequest.AUDIOFOCUS_GAIN
            )
        }
        
        hasAudioFocus = result == AudioFocusRequest.AUDIOFOCUS_REQUEST_GRANTED
        return hasAudioFocus
    }
    
    suspend fun abandonAudioFocus() {
        if (hasAudioFocus) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { systemAudioManager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                systemAudioManager.abandonAudioFocus(null)
            }
            hasAudioFocus = false
        }
    }
    
    // Background Music
    suspend fun playBackgroundMusic(track: AudioTrack) {
        if (!_isAudioEnabled.value) return
        
        stopBackgroundMusic()
        
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(track.filePath)
                setVolume(_musicVolume.value, _musicVolume.value)
                isLooping = track.isLooping
                prepare()
                start()
            }
            currentTrack = track
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    suspend fun stopBackgroundMusic() {
        mediaPlayer?.let {
            it.stop()
            it.release()
        }
        mediaPlayer = null
        currentTrack = null
    }
    
    suspend fun pauseBackgroundMusic() {
        mediaPlayer?.pause()
    }
    
    suspend fun resumeBackgroundMusic() {
        if (hasAudioFocus && _isAudioEnabled.value) {
            mediaPlayer?.start()
        }
    }
    
    // Sound Effects
    suspend fun loadSoundEffect(soundEffect: SoundEffect): Int {
        val soundId = soundPool?.load(soundEffect.filePath, 1) ?: -1
        if (soundId != -1) {
            soundEffectMap[soundEffect.id] = soundId
        }
        return soundId
    }
    
    suspend fun playSoundEffect(soundEffect: SoundEffect) {
        if (!_isAudioEnabled.value) return
        
        val soundId = soundEffectMap[soundEffect.id] ?: return
        val volume = _soundEffectsVolume.value * soundEffect.volume
        
        soundPool?.play(soundId, volume, volume, soundEffect.priority, 0, 1.0f)
    }
    
    suspend fun stopAllSoundEffects() {
        playingSounds.forEach { soundId ->
            soundPool?.stop(soundId)
        }
        playingSounds.clear()
    }
    
    // Volume Control
    suspend fun setMasterVolume(volume: Float) {
        _masterVolume.value = volume.coerceIn(0f, 1f)
        updateMediaPlayerVolume()
    }
    
    suspend fun setMusicVolume(volume: Float) {
        _musicVolume.value = volume.coerceIn(0f, 1f)
        updateMediaPlayerVolume()
    }
    
    suspend fun setSoundEffectsVolume(volume: Float) {
        _soundEffectsVolume.value = volume.coerceIn(0f, 1f)
    }
    
    private fun updateMediaPlayerVolume() {
        val volume = _masterVolume.value * _musicVolume.value
        mediaPlayer?.setVolume(volume, volume)
    }
    
    // Audio State
    suspend fun setAudioEnabled(enabled: Boolean) {
        _isAudioEnabled.value = enabled
        if (!enabled) {
            pauseAudio()
        } else if (hasAudioFocus) {
            resumeAudio()
        }
    }
    
    private fun pauseAudio() {
        mediaPlayer?.pause()
        stopAllSoundEffects()
    }
    
    private fun resumeAudio() {
        if (_isAudioEnabled.value) {
            mediaPlayer?.start()
        }
    }
    
    // Cleanup
    fun release() {
        stopBackgroundMusic()
        soundPool?.release()
        soundPool = null
        abandonAudioFocus()
    }
}

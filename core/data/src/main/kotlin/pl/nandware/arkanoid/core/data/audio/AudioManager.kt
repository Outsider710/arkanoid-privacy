package pl.nandware.arkanoid.core.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import pl.nandware.arkanoid.core.domain.model.Profile
import timber.log.Timber

/**
 * Nowy, prosty i wydajny system dźwięków dla Arkanoid
 * 
 * Używa:
 * - SoundPool dla efektów dźwiękowych (szybkie, wielokrotne odtwarzanie)
 * - MediaPlayer dla muzyki tła (długie, ciągłe odtwarzanie)
 * - AudioFocus dla integracji z systemem Android
 */
class AudioManager(private val context: Context) {
    
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val soundScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val audioGenerator = AudioGenerator(context)
    
    // SoundPool dla efektów dźwiękowych
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundType, Int>()
    private val soundFiles = mutableMapOf<SoundType, String>()
    
    // MediaPlayer dla muzyki tła
    private var backgroundMusicPlayer: MediaPlayer? = null
    private var currentMusicType: MusicType? = null
    
    // AudioFocus dla integracji z systemem
    private var audioFocusRequest: AudioFocusRequest? = null
    private var hasAudioFocus = false
    
    // Ustawienia audio
    private var soundEnabled = true
    private var musicEnabled = true
    private var soundVolume = 1.0f
    private var musicVolume = 0.7f
    
    // Stan
    private var isInitialized = false
    private var isPaused = false
    
    /**
     * Inicjalizuje system audio
     */
    fun initialize() {
        if (isInitialized) return
        
        try {
            initializeSoundPool()
            setupAudioFocus()
            loadSoundEffects()
            isInitialized = true
            Timber.d("AudioManager initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize AudioManager")
        }
    }
    
    /**
     * Inicjalizuje SoundPool dla efektów dźwiękowych
     */
    private fun initializeSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(8) // Maksymalnie 8 dźwięków jednocześnie
            .setAudioAttributes(audioAttributes)
            .build()
    }
    
    /**
     * Konfiguruje AudioFocus dla integracji z systemem
     */
    private fun setupAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            
            audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { focusChange ->
                    handleAudioFocusChange(focusChange)
                }
                .build()
        }
    }
    
    /**
     * Ładuje efekty dźwiękowe do SoundPool
     */
    private fun loadSoundEffects() {
        try {
            // Generuj pliki audio
            soundFiles.putAll(audioGenerator.generateAllSounds())
            
            // Załaduj do SoundPool
            soundFiles.forEach { (type, filePath) ->
                if (filePath.isNotEmpty()) {
                    val soundId = soundPool?.load(filePath, 1) ?: 0
                    if (soundId > 0) {
                        soundIds[type] = soundId
                        Timber.d("Loaded sound: $type -> $filePath")
                    }
                }
            }
            
            Timber.d("Sound effects loaded: ${soundIds.size} sounds")
        } catch (e: Exception) {
            Timber.e(e, "Error loading sound effects")
        }
    }
    
    /**
     * Odtwarza efekt dźwiękowy
     */
    fun playSound(profile: Profile?, type: SoundType) {
        if (!isInitialized || !soundEnabled) return
        
        val soundEnabled = profile?.settings?.soundEnabled ?: true
        if (!soundEnabled) return
        
        soundScope.launch {
            try {
                val soundId = soundIds[type] ?: return@launch
                if (soundId > 0) {
                    soundPool?.play(
                        soundId,
                        soundVolume,
                        soundVolume,
                        1, // priority
                        0, // loop (0 = no loop)
                        1.0f // rate
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Error playing sound: $type")
            }
        }
    }
    
    /**
     * Odtwarza muzykę tła
     */
    fun playBackgroundMusic(profile: Profile?, type: MusicType) {
        if (!isInitialized || !musicEnabled) return
        
        val musicEnabled = profile?.settings?.musicEnabled ?: true
        if (!musicEnabled) return
        
        if (currentMusicType == type && backgroundMusicPlayer?.isPlaying == true) {
            return // Już odtwarza ten typ muzyki
        }
        
        stopBackgroundMusic()
        currentMusicType = type
        
        soundScope.launch {
            try {
                // TODO: Dodać prawdziwe pliki muzyki w res/raw/
                // val musicResId = when (type) {
                //     MusicType.MENU -> R.raw.menu_music
                //     MusicType.GAMEPLAY -> R.raw.gameplay_music
                // }
                // 
                // backgroundMusicPlayer = MediaPlayer.create(context, musicResId).apply {
                //     isLooping = true
                //     setVolume(musicVolume, musicVolume)
                //     start()
                // }
                
                Timber.d("Background music started: $type (placeholder)")
            } catch (e: Exception) {
                Timber.e(e, "Error playing background music: $type")
            }
        }
    }
    
    /**
     * Zatrzymuje muzykę tła
     */
    fun stopBackgroundMusic() {
        backgroundMusicPlayer?.let { player ->
            if (player.isPlaying) {
                player.stop()
            }
            player.release()
        }
        backgroundMusicPlayer = null
        currentMusicType = null
    }
    
    /**
     * Pauzuje wszystkie dźwięki
     */
    fun pause() {
        if (isPaused) return
        
        isPaused = true
        soundPool?.autoPause()
        backgroundMusicPlayer?.pause()
        Timber.d("Audio paused")
    }
    
    /**
     * Wznawia wszystkie dźwięki
     */
    fun resume() {
        if (!isPaused) return
        
        isPaused = false
        soundPool?.autoResume()
        backgroundMusicPlayer?.start()
        Timber.d("Audio resumed")
    }
    
    /**
     * Zatrzymuje wszystkie dźwięki
     */
    fun stopAll() {
        soundPool?.stop(0) // Zatrzymaj wszystkie strumienie
        stopBackgroundMusic()
        Timber.d("All audio stopped")
    }
    
    /**
     * Ustawia głośność efektów dźwiękowych
     */
    fun setSoundVolume(volume: Float) {
        soundVolume = volume.coerceIn(0f, 1f)
    }
    
    /**
     * Ustawia głośność muzyki tła
     */
    fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        backgroundMusicPlayer?.setVolume(musicVolume, musicVolume)
    }
    
    /**
     * Włącza/wyłącza efekty dźwiękowe
     */
    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            soundPool?.stop(0) // Zatrzymaj wszystkie efekty
        }
    }
    
    /**
     * Włącza/wyłącza muzykę tła
     */
    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (!enabled) {
            stopBackgroundMusic()
        }
    }
    
    /**
     * Obsługuje zmiany AudioFocus
     */
    private fun handleAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasAudioFocus = true
                resume()
                Timber.d("Audio focus gained")
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasAudioFocus = false
                pause()
                Timber.d("Audio focus lost")
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                hasAudioFocus = false
                pause()
                Timber.d("Audio focus lost (transient)")
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // Zmniejsz głośność, ale nie zatrzymuj
                setMusicVolume(musicVolume * 0.3f)
                Timber.d("Audio focus lost (can duck)")
            }
        }
    }
    
    /**
     * Prosi o AudioFocus
     */
    private fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { request ->
                val result = audioManager.requestAudioFocus(request)
                hasAudioFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
                hasAudioFocus
            } ?: false
        } else {
            @Suppress("DEPRECATION")
            val result = audioManager.requestAudioFocus(
                { focusChange -> handleAudioFocusChange(focusChange) },
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
            hasAudioFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            hasAudioFocus
        }
    }
    
    /**
     * Zwraca AudioFocus
     */
    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { request ->
                audioManager.abandonAudioFocusRequest(request)
            }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
        hasAudioFocus = false
    }
    
    /**
     * Zwalnia zasoby
     */
    fun release() {
        stopAll()
        soundPool?.release()
        soundPool = null
        abandonAudioFocus()
        isInitialized = false
        Timber.d("AudioManager released")
    }
}

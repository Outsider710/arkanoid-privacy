package pl.nandware.arkanoid.core.data.audio

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.*
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * Generator dźwięków 8-bit w stylu retro dla Arkanoid
 * 
 * Tworzy krótkie, ostre efekty dźwiękowe w stylu klasycznych gier arcade
 */
class AudioGenerator(private val context: Context) {
    
    private val sampleRate = 44100
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val channelConfig = AudioFormat.CHANNEL_OUT_MONO
    
    // Katalog na wygenerowane pliki audio
    private val audioCacheDir = File(context.cacheDir, "audio_cache")
    
    init {
        // Utwórz katalog cache jeśli nie istnieje
        if (!audioCacheDir.exists()) {
            audioCacheDir.mkdirs()
        }
    }
    
    /**
     * Generuje wszystkie dźwięki gry i zapisuje je do cache
     */
    fun generateAllSounds(): Map<SoundType, String> {
        val soundFiles = mutableMapOf<SoundType, String>()
        
        try {
            // Generuj efekty dźwiękowe
            soundFiles[SoundType.BRICK_HIT] = generateBrickHitSound()
            soundFiles[SoundType.BRICK_STRONG_HIT] = generateBrickStrongHitSound()
            soundFiles[SoundType.BRICK_UNBREAKABLE_HIT] = generateBrickUnbreakableHitSound()
            soundFiles[SoundType.BRICK_BONUS_HIT] = generateBrickBonusHitSound()
            soundFiles[SoundType.PADDLE_HIT] = generatePaddleHitSound()
            soundFiles[SoundType.WALL_HIT] = generateWallHitSound()
            soundFiles[SoundType.BALL_LOST] = generateBallLostSound()
            soundFiles[SoundType.GAME_OVER] = generateGameOverSound()
            soundFiles[SoundType.LEVEL_UP] = generateLevelUpSound()
            soundFiles[SoundType.POWER_UP] = generatePowerUpSound()
            
            Timber.d("Generated ${soundFiles.size} sound effects")
        } catch (e: Exception) {
            Timber.e(e, "Error generating sounds")
        }
        
        return soundFiles
    }
    
    /**
     * Generuje dźwięk uderzenia w cegłę (normalną)
     */
    private fun generateBrickHitSound(): String {
        val duration = 0.1f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Krótki, ostry dźwięk z modulacją częstotliwości
            val frequency = 800f + 400f * sin(2 * PI * 20 * t).toFloat()
            val amplitude = (0.8f * exp(-t * 15)).toFloat() // Szybki decay
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "brick_hit.wav")
    }
    
    /**
     * Generuje dźwięk uderzenia w mocną cegłę
     */
    private fun generateBrickStrongHitSound(): String {
        val duration = 0.12f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Niższy, bardziej metaliczny dźwięk
            val frequency = 400f + 200f * sin(2 * PI * 15 * t).toFloat()
            val amplitude = (0.9f * exp(-t * 10)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "brick_strong_hit.wav")
    }
    
    /**
     * Generuje dźwięk uderzenia w niezniszczalną cegłę
     */
    private fun generateBrickUnbreakableHitSound(): String {
        val duration = 0.15f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Głęboki, dudniący dźwięk
            val frequency = 200f + 100f * sin(2 * PI * 8 * t).toFloat()
            val amplitude = (0.7f * exp(-t * 6)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "brick_unbreakable_hit.wav")
    }
    
    /**
     * Generuje dźwięk uderzenia w bonusową cegłę
     */
    private fun generateBrickBonusHitSound(): String {
        val duration = 0.2f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Wysoki, melodyjny dźwięk
            val frequency = 1200f + 600f * sin(2 * PI * 25 * t).toFloat()
            val amplitude = (0.6f * exp(-t * 8)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "brick_bonus_hit.wav")
    }
    
    /**
     * Generuje dźwięk uderzenia w paletkę
     */
    private fun generatePaddleHitSound(): String {
        val duration = 0.08f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Krótki, miękkie uderzenie
            val frequency = 300f + 150f * sin(2 * PI * 12 * t).toFloat()
            val amplitude = (0.5f * exp(-t * 20)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "paddle_hit.wav")
    }
    
    /**
     * Generuje dźwięk uderzenia w ścianę
     */
    private fun generateWallHitSound(): String {
        val duration = 0.06f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Krótki, ostry dźwięk
            val frequency = 600f + 300f * sin(2 * PI * 30 * t).toFloat()
            val amplitude = (0.4f * exp(-t * 25)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "wall_hit.wav")
    }
    
    /**
     * Generuje dźwięk utraty piłki
     */
    private fun generateBallLostSound(): String {
        val duration = 0.3f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Opadający dźwięk
            val frequency = 400f - 200f * t
            val amplitude = (0.6f * exp(-t * 4)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "ball_lost.wav")
    }
    
    /**
     * Generuje dźwięk końca gry
     */
    private fun generateGameOverSound(): String {
        val duration = 1.5f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Dramatyczny, opadający dźwięk
            val frequency = 300f - 150f * t
            val amplitude = (0.8f * exp(-t * 1.5)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "game_over.wav")
    }
    
    /**
     * Generuje dźwięk awansu poziomu
     */
    private fun generateLevelUpSound(): String {
        val duration = 0.8f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Wznoszący się, triumfalny dźwięk
            val frequency = 200f + 400f * t
            val amplitude = (0.7f * sin(PI * t / duration)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "level_up.wav")
    }
    
    /**
     * Generuje dźwięk power-up
     */
    private fun generatePowerUpSound(): String {
        val duration = 0.4f
        val samples = (sampleRate * duration).toInt()
        val sound = ShortArray(samples)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / sampleRate
            // Magiczny, błyszczący dźwięk
            val frequency = 800f + 400f * sin(2 * PI * 30 * t).toFloat()
            val amplitude = (0.5f * exp(-t * 5)).toFloat()
            val wave = sin(2 * PI * frequency * t).toFloat()
            sound[i] = (wave * amplitude * Short.MAX_VALUE).toInt().toShort()
        }
        
        return saveSoundToFile(sound, "power_up.wav")
    }
    
    /**
     * Zapisuje dźwięk do pliku WAV
     */
    private fun saveSoundToFile(sound: ShortArray, filename: String): String {
        val file = File(audioCacheDir, filename)
        
        try {
            val outputStream = FileOutputStream(file)
            val byteArrayOutputStream = ByteArrayOutputStream()
            
            // WAV header
            val header = createWavHeader(sound.size * 2) // 2 bytes per sample
            byteArrayOutputStream.write(header)
            
            // Convert shorts to bytes (little-endian)
            for (sample in sound) {
                byteArrayOutputStream.write(sample.toInt() and 0xFF)
                byteArrayOutputStream.write((sample.toInt() shr 8) and 0xFF)
            }
            
            outputStream.write(byteArrayOutputStream.toByteArray())
            outputStream.close()
            
            Timber.d("Saved sound to: ${file.absolutePath}")
            return file.absolutePath
        } catch (e: Exception) {
            Timber.e(e, "Error saving sound file: $filename")
            return ""
        }
    }
    
    /**
     * Tworzy nagłówek WAV
     */
    private fun createWavHeader(dataSize: Int): ByteArray {
        val header = ByteArray(44)
        var offset = 0
        
        // RIFF header
        "RIFF".toByteArray().copyInto(header, offset)
        offset += 4
        (dataSize + 36).toByteArray().copyInto(header, offset) // File size - 8
        offset += 4
        "WAVE".toByteArray().copyInto(header, offset)
        offset += 4
        
        // fmt chunk
        "fmt ".toByteArray().copyInto(header, offset)
        offset += 4
        16.toByteArray().copyInto(header, offset) // Chunk size
        offset += 4
        1.toByteArray().copyInto(header, offset) // Audio format (PCM)
        offset += 2
        1.toByteArray().copyInto(header, offset) // Number of channels
        offset += 2
        sampleRate.toByteArray().copyInto(header, offset) // Sample rate
        offset += 4
        (sampleRate * 2).toByteArray().copyInto(header, offset) // Byte rate
        offset += 4
        2.toByteArray().copyInto(header, offset) // Block align
        offset += 2
        16.toByteArray().copyInto(header, offset) // Bits per sample
        offset += 2
        
        // data chunk
        "data".toByteArray().copyInto(header, offset)
        offset += 4
        dataSize.toByteArray().copyInto(header, offset) // Data size
        
        return header
    }
    
    /**
     * Czyści cache audio
     */
    fun clearCache() {
        try {
            if (audioCacheDir.exists()) {
                audioCacheDir.deleteRecursively()
                audioCacheDir.mkdirs()
            }
            Timber.d("Audio cache cleared")
        } catch (e: Exception) {
            Timber.e(e, "Error clearing audio cache")
        }
    }
}

// Extension functions for byte array operations
private fun Int.toByteArray(): ByteArray {
    return byteArrayOf(
        (this and 0xFF).toByte(),
        ((this shr 8) and 0xFF).toByte(),
        ((this shr 16) and 0xFF).toByte(),
        ((this shr 24) and 0xFF).toByte()
    )
}

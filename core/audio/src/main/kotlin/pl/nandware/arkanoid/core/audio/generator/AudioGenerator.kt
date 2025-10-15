package pl.nandware.arkanoid.core.audio.generator

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generates 8-bit retro sound effects and music
 */
@Singleton
class AudioGenerator @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val SAMPLE_RATE = 44100
        private const val BITS_PER_SAMPLE = 16
        private const val CHANNELS = 1 // Mono
        private const val BYTES_PER_SAMPLE = BITS_PER_SAMPLE / 8
        private const val BLOCK_ALIGN = CHANNELS * BYTES_PER_SAMPLE
        private const val BYTE_RATE = SAMPLE_RATE * BLOCK_ALIGN
    }
    
    /**
     * Generates a beep sound
     */
    suspend fun generateBeep(
        frequency: Float,
        duration: Float,
        volume: Float = 0.5f
    ): String = withContext(Dispatchers.IO) {
        val samples = (SAMPLE_RATE * duration).toInt()
        val audioData = ByteArray(samples * BYTES_PER_SAMPLE)
        
        for (i in 0 until samples) {
            val sample = (Math.sin(2 * Math.PI * frequency * i / SAMPLE_RATE) * volume * Short.MAX_VALUE).toInt()
            val sampleBytes = shortToBytes(sample.toShort())
            
            val index = i * BYTES_PER_SAMPLE
            audioData[index] = sampleBytes[0]
            audioData[index + 1] = sampleBytes[1]
        }
        
        val file = File(context.cacheDir, "beep_${frequency.toInt()}_${duration.toInt()}.wav")
        writeWavFile(file, audioData)
        file.absolutePath
    }
    
    /**
     * Generates a brick break sound
     */
    suspend fun generateBrickBreak(): String = withContext(Dispatchers.IO) {
        val duration = 0.3f
        val samples = (SAMPLE_RATE * duration).toInt()
        val audioData = ByteArray(samples * BYTES_PER_SAMPLE)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / SAMPLE_RATE
            val envelope = Math.exp(-t * 8) // Exponential decay
            val noise = (Math.random() - 0.5) * 2 // White noise
            val sample = (noise * envelope * 0.3 * Short.MAX_VALUE).toInt()
            
            val sampleBytes = shortToBytes(sample.toShort())
            val index = i * BYTES_PER_SAMPLE
            audioData[index] = sampleBytes[0]
            audioData[index + 1] = sampleBytes[1]
        }
        
        val file = File(context.cacheDir, "brick_break.wav")
        writeWavFile(file, audioData)
        file.absolutePath
    }
    
    /**
     * Generates a paddle hit sound
     */
    suspend fun generatePaddleHit(): String = withContext(Dispatchers.IO) {
        val duration = 0.1f
        val samples = (SAMPLE_RATE * duration).toInt()
        val audioData = ByteArray(samples * BYTES_PER_SAMPLE)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / SAMPLE_RATE
            val envelope = Math.exp(-t * 20) // Quick decay
            val frequency = 800f + (Math.random() * 400f).toFloat() // Frequency sweep
            val sample = (Math.sin(2 * Math.PI * frequency * t) * envelope * 0.4 * Short.MAX_VALUE).toInt()
            
            val sampleBytes = shortToBytes(sample.toShort())
            val index = i * BYTES_PER_SAMPLE
            audioData[index] = sampleBytes[0]
            audioData[index + 1] = sampleBytes[1]
        }
        
        val file = File(context.cacheDir, "paddle_hit.wav")
        writeWavFile(file, audioData)
        file.absolutePath
    }
    
    /**
     * Generates a power-up sound
     */
    suspend fun generatePowerUp(): String = withContext(Dispatchers.IO) {
        val duration = 0.5f
        val samples = (SAMPLE_RATE * duration).toInt()
        val audioData = ByteArray(samples * BYTES_PER_SAMPLE)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / SAMPLE_RATE
            val envelope = Math.sin(Math.PI * t / duration) // Sine envelope
            val frequency = 400f + (t * 600f) // Rising frequency
            val sample = (Math.sin(2 * Math.PI * frequency * t) * envelope * 0.5 * Short.MAX_VALUE).toInt()
            
            val sampleBytes = shortToBytes(sample.toShort())
            val index = i * BYTES_PER_SAMPLE
            audioData[index] = sampleBytes[0]
            audioData[index + 1] = sampleBytes[1]
        }
        
        val file = File(context.cacheDir, "power_up.wav")
        writeWavFile(file, audioData)
        file.absolutePath
    }
    
    /**
     * Generates background music
     */
    suspend fun generateBackgroundMusic(): String = withContext(Dispatchers.IO) {
        val duration = 30f // 30 seconds loop
        val samples = (SAMPLE_RATE * duration).toInt()
        val audioData = ByteArray(samples * BYTES_PER_SAMPLE)
        
        // Simple 8-bit style melody
        val melody = listOf(261.63f, 293.66f, 329.63f, 349.23f, 392.00f, 440.00f, 493.88f, 523.25f)
        
        for (i in 0 until samples) {
            val t = i.toFloat() / SAMPLE_RATE
            val noteIndex = ((t * 2) % melody.size).toInt()
            val frequency = melody[noteIndex]
            val envelope = Math.sin(Math.PI * ((t * 2) % 1f)) // Square wave envelope
            val sample = (Math.sin(2 * Math.PI * frequency * t) * envelope * 0.2 * Short.MAX_VALUE).toInt()
            
            val sampleBytes = shortToBytes(sample.toShort())
            val index = i * BYTES_PER_SAMPLE
            audioData[index] = sampleBytes[0]
            audioData[index + 1] = sampleBytes[1]
        }
        
        val file = File(context.cacheDir, "background_music.wav")
        writeWavFile(file, audioData)
        file.absolutePath
    }
    
    private fun shortToBytes(value: Short): ByteArray {
        return byteArrayOf(
            (value.toInt() and 0xFF).toByte(),
            ((value.toInt() shr 8) and 0xFF).toByte()
        )
    }
    
    private fun writeWavFile(file: File, audioData: ByteArray) {
        FileOutputStream(file).use { fos ->
            // WAV header
            val header = ByteArray(44)
            val dataSize = audioData.size
            val fileSize = dataSize + 36
            
            // RIFF header
            header[0] = 'R'.code.toByte()
            header[1] = 'I'.code.toByte()
            header[2] = 'F'.code.toByte()
            header[3] = 'F'.code.toByte()
            
            // File size
            header[4] = (fileSize and 0xFF).toByte()
            header[5] = ((fileSize shr 8) and 0xFF).toByte()
            header[6] = ((fileSize shr 16) and 0xFF).toByte()
            header[7] = ((fileSize shr 24) and 0xFF).toByte()
            
            // WAVE format
            header[8] = 'W'.code.toByte()
            header[9] = 'A'.code.toByte()
            header[10] = 'V'.code.toByte()
            header[11] = 'E'.code.toByte()
            
            // fmt chunk
            header[12] = 'f'.code.toByte()
            header[13] = 'm'.code.toByte()
            header[14] = 't'.code.toByte()
            header[15] = ' '.code.toByte()
            
            // fmt chunk size
            header[16] = 16
            header[17] = 0
            header[18] = 0
            header[19] = 0
            
            // Audio format (PCM)
            header[20] = 1
            header[21] = 0
            
            // Number of channels
            header[22] = CHANNELS.toByte()
            header[23] = 0
            
            // Sample rate
            header[24] = (SAMPLE_RATE and 0xFF).toByte()
            header[25] = ((SAMPLE_RATE shr 8) and 0xFF).toByte()
            header[26] = ((SAMPLE_RATE shr 16) and 0xFF).toByte()
            header[27] = ((SAMPLE_RATE shr 24) and 0xFF).toByte()
            
            // Byte rate
            header[28] = (BYTE_RATE and 0xFF).toByte()
            header[29] = ((BYTE_RATE shr 8) and 0xFF).toByte()
            header[30] = ((BYTE_RATE shr 16) and 0xFF).toByte()
            header[31] = ((BYTE_RATE shr 24) and 0xFF).toByte()
            
            // Block align
            header[32] = (BLOCK_ALIGN and 0xFF).toByte()
            header[33] = ((BLOCK_ALIGN shr 8) and 0xFF).toByte()
            
            // Bits per sample
            header[34] = (BITS_PER_SAMPLE and 0xFF).toByte()
            header[35] = ((BITS_PER_SAMPLE shr 8) and 0xFF).toByte()
            
            // data chunk
            header[36] = 'd'.code.toByte()
            header[37] = 'a'.code.toByte()
            header[38] = 't'.code.toByte()
            header[39] = 'a'.code.toByte()
            
            // Data size
            header[40] = (dataSize and 0xFF).toByte()
            header[41] = ((dataSize shr 8) and 0xFF).toByte()
            header[42] = ((dataSize shr 16) and 0xFF).toByte()
            header[43] = ((dataSize shr 24) and 0xFF).toByte()
            
            fos.write(header)
            fos.write(audioData)
        }
    }
}

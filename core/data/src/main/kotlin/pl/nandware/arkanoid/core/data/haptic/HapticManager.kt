package pl.nandware.arkanoid.core.data.haptic

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import pl.nandware.arkanoid.core.domain.model.Profile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

class HapticManager(private val context: Context) {
    
    private val hapticScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }
    
    fun vibrate(profile: Profile?, type: VibrationType) {
        Timber.d("Vibrate: type=$type, profile=${profile?.username}")
        
        val hasVibratePermission = ContextCompat.checkSelfPermission(context, android.Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED
        
        if (!hasVibratePermission) {
            Timber.w("No VIBRATE permission")
            return
        }
        
        val vibrationEnabled = profile?.settings?.vibrationEnabled ?: true
        if (!vibrationEnabled) {
            return
        }
        
        hapticScope.launch {
            try {
                when (type) {
                    VibrationType.BRICK_HIT -> vibrateBrickHit()
                    VibrationType.PADDLE_HIT -> vibratePaddleHit()
                    VibrationType.WALL_HIT -> vibrateWallHit()
                    VibrationType.GAME_OVER -> vibrateGameOver()
                    VibrationType.LEVEL_UP -> vibrateLevelUp()
                }
            } catch (e: Exception) {
                Timber.e(e, "Error vibrating")
            }
        }
    }
    
    private fun vibrateBrickHit() {
        if (vibrator == null) {
            Timber.w("Vibrator is null")
            return
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(50)
        }
    }
    
    private fun vibratePaddleHit() {
        if (vibrator == null) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(30)
        }
    }
    
    private fun vibrateWallHit() {
        if (vibrator == null) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(40)
        }
    }
    
    private fun vibrateGameOver() {
        if (vibrator == null) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pattern = longArrayOf(0, 200, 100, 200, 100, 200)
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            val pattern = longArrayOf(0, 200, 100, 200, 100, 200)
            vibrator?.vibrate(pattern, -1)
        }
    }
    
    private fun vibrateLevelUp() {
        if (vibrator == null) return
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pattern = longArrayOf(0, 100, 50, 100, 50, 100)
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            val pattern = longArrayOf(0, 100, 50, 100, 50, 100)
            vibrator?.vibrate(pattern, -1)
        }
    }
}

enum class VibrationType {
    BRICK_HIT,
    PADDLE_HIT,
    WALL_HIT,
    GAME_OVER,
    LEVEL_UP
}

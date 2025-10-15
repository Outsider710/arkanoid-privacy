package pl.nandware.arkanoid.core.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Retro Color Palette
val RetroPurple = Color(0xFF6A4C93)
val RetroPink = Color(0xFFFF6B9D)
val RetroYellow = Color(0xFFFFE66D)
val RetroGreen = Color(0xFF4ECDC4)
val RetroBlue = Color(0xFF45B7D1)
val RetroOrange = Color(0xFFFF8A80)
val RetroRed = Color(0xFFFF5722)

// Dark theme colors
val RetroDarkBackground = Color(0xFF1A1A2E)
val RetroDarkSurface = Color(0xFF16213E)
val RetroDarkPrimary = Color(0xFF0F3460)
val RetroDarkSecondary = Color(0xFFE94560)
val RetroDarkTertiary = Color(0xFF0F4C75)

// Light theme colors
val RetroLightBackground = Color(0xFFF8F9FA)
val RetroLightSurface = Color(0xFFFFFFFF)
val RetroLightPrimary = Color(0xFF0077B6)
val RetroLightSecondary = Color(0xFF00B4D8)
val RetroLightTertiary = Color(0xFF90E0EF)

// Game specific colors
val BrickNormal = Color(0xFF4CAF50)
val BrickStrong = Color(0xFFFF9800)
val BrickUnbreakable = Color(0xFF9E9E9E)
val BrickBonus = Color(0xFFFFEB3B)
val BrickExplosive = Color(0xFFF44336)

val PaddleColor = Color(0xFF2196F3)
val BallColor = Color(0xFFFFFFFF)
val WallColor = Color(0xFF795548)

val PowerUpExtraLife = Color(0xFF4CAF50)
val PowerUpEnlargePaddle = Color(0xFF2196F3)
val PowerUpShrinkPaddle = Color(0xFFFF9800)
val PowerUpMultiBall = Color(0xFF9C27B0)
val PowerUpLaserPaddle = Color(0xFFF44336)
val PowerUpStickyPaddle = Color(0xFF607D8B)
val PowerUpSlowBall = Color(0xFF00BCD4)
val PowerUpFastBall = Color(0xFFFF5722)
val PowerUpExtraPoints = Color(0xFFFFEB3B)
val PowerUpShield = Color(0xFF9E9E9E)

private val DarkColorScheme = darkColorScheme(
    primary = RetroDarkPrimary,
    onPrimary = Color.White,
    secondary = RetroDarkSecondary,
    onSecondary = Color.White,
    tertiary = RetroDarkTertiary,
    onTertiary = Color.White,
    background = RetroDarkBackground,
    onBackground = Color.White,
    surface = RetroDarkSurface,
    onSurface = Color.White,
    error = RetroRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RetroLightPrimary,
    onPrimary = Color.White,
    secondary = RetroLightSecondary,
    onSecondary = Color.White,
    tertiary = RetroLightTertiary,
    onTertiary = Color.White,
    background = RetroLightBackground,
    onBackground = Color.Black,
    surface = RetroLightSurface,
    onSurface = Color.Black,
    error = RetroRed,
    onError = Color.White
)

@Composable
fun RetroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RetroTypography,
        content = content
    )
}

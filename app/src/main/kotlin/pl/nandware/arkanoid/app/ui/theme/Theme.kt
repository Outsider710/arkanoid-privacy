package pl.nandware.arkanoid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Retro neon colors inspired by 80s arcade games
private val RetroDarkColorScheme =
    darkColorScheme(
        primary = Color(0xFF00FFFF),        // Cyan neon
        onPrimary = Color(0xFF000000),      // Black
        primaryContainer = Color(0xFF003333), // Dark cyan
        onPrimaryContainer = Color(0xFF00FFFF),
        
        secondary = Color(0xFFFF00FF),      // Magenta neon
        onSecondary = Color(0xFF000000),    // Black
        secondaryContainer = Color(0xFF330033), // Dark magenta
        onSecondaryContainer = Color(0xFFFF00FF),
        
        tertiary = Color(0xFF00FF00),       // Green neon
        onTertiary = Color(0xFF000000),     // Black
        tertiaryContainer = Color(0xFF003300), // Dark green
        onTertiaryContainer = Color(0xFF00FF00),
        
        background = Color(0xFF000000),     // Pure black
        onBackground = Color(0xFF00FFFF),   // Cyan text
        surface = Color(0xFF111111),        // Dark gray
        onSurface = Color(0xFF00FFFF),      // Cyan text
        surfaceVariant = Color(0xFF222222), // Lighter gray
        onSurfaceVariant = Color(0xFF00FF00), // Green text
        
        error = Color(0xFFFF0000),          // Red neon
        onError = Color(0xFF000000),        // Black
        errorContainer = Color(0xFF330000), // Dark red
        onErrorContainer = Color(0xFFFF0000),
        
        outline = Color(0xFF00FFFF),        // Cyan outline
        outlineVariant = Color(0xFF444444), // Gray outline
        scrim = Color(0x80000000),          // Semi-transparent black
    )

private val RetroLightColorScheme =
    lightColorScheme(
        primary = Color(0xFF006666),        // Dark cyan
        onPrimary = Color(0xFFFFFFFF),      // White
        primaryContainer = Color(0xFF00FFFF), // Cyan neon
        onPrimaryContainer = Color(0xFF000000),
        
        secondary = Color(0xFF660066),      // Dark magenta
        onSecondary = Color(0xFFFFFFFF),    // White
        secondaryContainer = Color(0xFFFF00FF), // Magenta neon
        onSecondaryContainer = Color(0xFF000000),
        
        tertiary = Color(0xFF006600),       // Dark green
        onTertiary = Color(0xFFFFFFFF),     // White
        tertiaryContainer = Color(0xFF00FF00), // Green neon
        onTertiaryContainer = Color(0xFF000000),
        
        background = Color(0xFFFFFFFF),     // White
        onBackground = Color(0xFF000000),   // Black text
        surface = Color(0xFFF0F0F0),        // Light gray
        onSurface = Color(0xFF000000),      // Black text
        surfaceVariant = Color(0xFFE0E0E0), // Lighter gray
        onSurfaceVariant = Color(0xFF006600), // Dark green text
        
        error = Color(0xFFCC0000),          // Dark red
        onError = Color(0xFFFFFFFF),        // White
        errorContainer = Color(0xFFFF0000), // Red neon
        onErrorContainer = Color(0xFF000000),
        
        outline = Color(0xFF006666),        // Dark cyan outline
        outlineVariant = Color(0xFFCCCCCC), // Light gray outline
        scrim = Color(0x80000000),          // Semi-transparent black
    )

@Composable
fun ArkanoidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme =
        if (darkTheme) {
            RetroDarkColorScheme
        } else {
            RetroLightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RetroTypography,
        content = content,
    )
}

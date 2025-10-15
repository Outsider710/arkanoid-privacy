package pl.nandware.arkanoid.feature.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import pl.nandware.arkanoid.feature.game.R

/**
 * Ściana w stylu retro Arkanoid
 */
@Composable
fun RetroWall(
    isVertical: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF808080), // Szary
                        Color(0xFF606060)  // Ciemniejszy szary
                    )
                )
            )
    )
}

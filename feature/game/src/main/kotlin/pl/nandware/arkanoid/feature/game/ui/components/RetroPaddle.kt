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
 * Paletka w stylu retro Arkanoid
 */
@Composable
fun RetroPaddle(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF00BFFF), // Niebieski
                        Color(0xFF0080FF)  // Ciemniejszy niebieski
                    )
                )
            )
    )
}

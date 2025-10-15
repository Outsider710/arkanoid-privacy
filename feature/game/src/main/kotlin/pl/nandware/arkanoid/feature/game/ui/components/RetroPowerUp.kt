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
 * Power-up w stylu retro Arkanoid
 */
@Composable
fun RetroPowerUp(
    type: PowerUpType,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (type) {
        PowerUpType.EXTRA_LIFE -> Color.Green
        PowerUpType.ENLARGE_PADDLE -> Color.Cyan
        PowerUpType.DUPLICATE_BALLS -> Color.Magenta
        PowerUpType.PASS_THROUGH -> Color.Yellow
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        backgroundColor,
                        backgroundColor.copy(alpha = 0.7f)
                    )
                )
            )
    )
}

enum class PowerUpType {
    EXTRA_LIFE,        // Zielony - +1 życie
    ENLARGE_PADDLE,    // Jasnoniebieski - powiększenie paletki
    DUPLICATE_BALLS,   // Magenta - duplikacja piłek
    PASS_THROUGH       // Żółty - przechodzenie przez cegły
}

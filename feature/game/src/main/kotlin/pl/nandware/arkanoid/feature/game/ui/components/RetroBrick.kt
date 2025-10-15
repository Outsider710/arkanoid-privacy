package pl.nandware.arkanoid.feature.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
 * Cegła w stylu retro Arkanoid
 */
@Composable
fun RetroBrick(
    type: BrickType,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (type) {
        BrickType.NORMAL -> Color.Red
        BrickType.STRONG -> Color.Blue
        BrickType.UNBREAKABLE -> Color.Gray
        BrickType.BONUS -> Color.Yellow
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        backgroundColor,
                        backgroundColor.copy(alpha = 0.8f)
                    )
                )
            )
            .border(1.dp, Color.Black, RoundedCornerShape(2.dp))
    )
}

enum class BrickType {
    NORMAL,      // Czerwona - 1 uderzenie
    STRONG,      // Niebieska - 2 uderzenia  
    UNBREAKABLE, // Szara - niezniszczalna
    BONUS        // Żółta - bonusowa
}

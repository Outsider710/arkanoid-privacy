package pl.nandware.arkanoid.feature.game.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
    val backgroundDrawable = when (type) {
        BrickType.NORMAL -> R.drawable.brick_normal
        BrickType.STRONG -> R.drawable.brick_strong
        BrickType.UNBREAKABLE -> R.drawable.brick_unbreakable
        BrickType.BONUS -> R.drawable.brick_bonus
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
    ) {
        Image(
            painter = painterResource(backgroundDrawable),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

enum class BrickType {
    NORMAL,      // Czerwona - 1 uderzenie
    STRONG,      // Niebieska - 2 uderzenia  
    UNBREAKABLE, // Szara - niezniszczalna
    BONUS        // Żółta - bonusowa
}

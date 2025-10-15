package pl.nandware.arkanoid.feature.game.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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
    val backgroundDrawable = if (isVertical) R.drawable.wall_vertical else R.drawable.wall_horizontal
    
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

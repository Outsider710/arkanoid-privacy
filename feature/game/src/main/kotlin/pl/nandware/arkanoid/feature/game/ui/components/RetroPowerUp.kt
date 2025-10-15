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
 * Power-up w stylu retro Arkanoid
 */
@Composable
fun RetroPowerUp(
    type: PowerUpType,
    modifier: Modifier = Modifier
) {
    val backgroundDrawable = when (type) {
        PowerUpType.EXTRA_LIFE -> R.drawable.power_up_extra_life
        PowerUpType.ENLARGE_PADDLE -> R.drawable.power_up_enlarge_paddle
        PowerUpType.DUPLICATE_BALLS -> R.drawable.power_up_duplicate_balls
        PowerUpType.PASS_THROUGH -> R.drawable.power_up_pass_through
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
    ) {
        Image(
            painter = painterResource(backgroundDrawable),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

enum class PowerUpType {
    EXTRA_LIFE,        // Zielony - +1 życie
    ENLARGE_PADDLE,    // Jasnoniebieski - powiększenie paletki
    DUPLICATE_BALLS,   // Magenta - duplikacja piłek
    PASS_THROUGH       // Żółty - przechodzenie przez cegły
}

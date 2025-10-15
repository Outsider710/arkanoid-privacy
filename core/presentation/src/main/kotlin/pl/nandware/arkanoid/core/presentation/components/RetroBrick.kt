package pl.nandware.arkanoid.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pl.nandware.arkanoid.core.domain.model.BrickType

@Composable
fun RetroBrick(
    brickType: BrickType,
    modifier: Modifier = Modifier,
    isDestroyed: Boolean = false,
    isHit: Boolean = false
) {
    val colors = when (brickType) {
        BrickType.NORMAL -> BrickColors.normal()
        BrickType.STRONG -> BrickColors.strong()
        BrickType.UNBREAKABLE -> BrickColors.unbreakable()
        BrickType.BONUS -> BrickColors.bonus()
        BrickType.EXPLOSIVE -> BrickColors.explosive()
    }
    
    val alpha = if (isDestroyed) 0f else if (isHit) 0.5f else 1f
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(
                brush = colors.background,
                alpha = alpha
            )
            .border(
                width = 1.dp,
                color = colors.border,
                shape = RoundedCornerShape(4.dp),
                alpha = alpha
            )
    ) {
        // Brick pattern overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(2.dp)
                )
        )
        
        // Brick type indicator
        when (brickType) {
            BrickType.STRONG -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(8.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(4.dp)
                        )
                )
            }
            BrickType.BONUS -> {
                Text(
                    text = "★",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            BrickType.EXPLOSIVE -> {
                Text(
                    text = "💥",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> {}
        }
    }
}

data class BrickColors(
    val background: Brush,
    val border: Color
) {
    companion object {
        fun normal() = BrickColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4CAF50),
                    Color(0xFF2E7D32)
                )
            ),
            border = Color(0xFF1B5E20)
        )
        
        fun strong() = BrickColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFF9800),
                    Color(0xFFF57C00)
                )
            ),
            border = Color(0xFFE65100)
        )
        
        fun unbreakable() = BrickColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9E9E9E),
                    Color(0xFF616161)
                )
            ),
            border = Color(0xFF424242)
        )
        
        fun bonus() = BrickColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFEB3B),
                    Color(0xFFFBC02D)
                )
            ),
            border = Color(0xFFF57F17)
        )
        
        fun explosive() = BrickColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF44336),
                    Color(0xFFD32F2F)
                )
            ),
            border = Color(0xFFB71C1C)
        )
    }
}

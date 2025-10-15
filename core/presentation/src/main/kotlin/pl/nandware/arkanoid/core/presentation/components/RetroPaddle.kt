package pl.nandware.arkanoid.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun RetroPaddle(
    modifier: Modifier = Modifier,
    isEnlarged: Boolean = false,
    isShrunk: Boolean = false,
    hasLaser: Boolean = false,
    isSticky: Boolean = false
) {
    val width = when {
        isEnlarged -> 1.5f
        isShrunk -> 0.7f
        else -> 1f
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth(width)
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF2196F3),
                        Color(0xFF1976D2),
                        Color(0xFF0D47A1)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color(0xFF0277BD),
                shape = RoundedCornerShape(6.dp)
            )
    ) {
        // Paddle highlight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.3f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.1f)
                        )
                    ),
                    shape = RoundedCornerShape(5.dp)
                )
        )
        
        // Power-up indicators
        if (hasLaser) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        color = Color.Red,
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
        
        if (isSticky) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        color = Color.Yellow,
                        shape = RoundedCornerShape(0.5.dp)
                    )
            )
        }
    }
}

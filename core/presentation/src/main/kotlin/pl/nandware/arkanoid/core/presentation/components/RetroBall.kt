package pl.nandware.arkanoid.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun RetroBall(
    modifier: Modifier = Modifier,
    isFast: Boolean = false,
    isSlow: Boolean = false,
    hasShield: Boolean = false
) {
    val size = when {
        isFast -> 8.dp
        isSlow -> 12.dp
        else -> 10.dp
    }
    
    val colors = when {
        isFast -> BallColors.fast()
        isSlow -> BallColors.slow()
        hasShield -> BallColors.shield()
        else -> BallColors.normal()
    }
    
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        colors.primary,
                        colors.secondary
                    )
                )
            )
            .border(
                width = 1.dp,
                color = colors.border,
                shape = CircleShape
            )
    ) {
        // Ball highlight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.8f),
                            Color.Transparent
                        ),
                        radius = size.value / 2
                    ),
                    shape = CircleShape
                )
        )
        
        // Speed indicator
        if (isFast) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .background(
                        color = Color.Red.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
            )
        }
        
        if (isSlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .background(
                        color = Color.Blue.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
            )
        }
        
        // Shield indicator
        if (hasShield) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
                    .background(
                        color = Color.Cyan.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
            )
        }
    }
}

data class BallColors(
    val primary: Color,
    val secondary: Color,
    val border: Color
) {
    companion object {
        fun normal() = BallColors(
            primary = Color(0xFF2196F3),
            secondary = Color(0xFF1976D2),
            border = Color(0xFF0D47A1)
        )
        
        fun fast() = BallColors(
            primary = Color(0xFFFF5722),
            secondary = Color(0xFFD32F2F),
            border = Color(0xFFB71C1C)
        )
        
        fun slow() = BallColors(
            primary = Color(0xFF00BCD4),
            secondary = Color(0xFF0097A7),
            border = Color(0xFF006064)
        )
        
        fun shield() = BallColors(
            primary = Color(0xFF9C27B0),
            secondary = Color(0xFF7B1FA2),
            border = Color(0xFF4A148C)
        )
    }
}

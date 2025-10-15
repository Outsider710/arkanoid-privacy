package pl.nandware.arkanoid.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun RetroCard(
    modifier: Modifier = Modifier,
    variant: RetroCardVariant = RetroCardVariant.DEFAULT,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = when (variant) {
        RetroCardVariant.DEFAULT -> RetroCardColors.default()
        RetroCardVariant.PRIMARY -> RetroCardColors.primary()
        RetroCardVariant.SECONDARY -> RetroCardColors.secondary()
        RetroCardVariant.ACCENT -> RetroCardColors.accent()
    }
    
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.background)
            .border(
                width = 2.dp,
                color = colors.border,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

enum class RetroCardVariant {
    DEFAULT,
    PRIMARY,
    SECONDARY,
    ACCENT
}

data class RetroCardColors(
    val background: Brush,
    val border: Color
) {
    companion object {
        fun default() = RetroCardColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF424242),
                    Color(0xFF212121)
                )
            ),
            border = Color(0xFF757575)
        )
        
        fun primary() = RetroCardColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1976D2),
                    Color(0xFF0D47A1)
                )
            ),
            border = Color(0xFF0277BD)
        )
        
        fun secondary() = RetroCardColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4CAF50),
                    Color(0xFF2E7D32)
                )
            ),
            border = Color(0xFF1B5E20)
        )
        
        fun accent() = RetroCardColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFF9800),
                    Color(0xFFF57C00)
                )
            ),
            border = Color(0xFFE65100)
        )
    }
}

package pl.nandware.arkanoid.core.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RetroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: RetroButtonVariant = RetroButtonVariant.PRIMARY,
    size: RetroButtonSize = RetroButtonSize.MEDIUM
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "button_scale"
    )
    
    val colors = when (variant) {
        RetroButtonVariant.PRIMARY -> RetroButtonColors.primary()
        RetroButtonVariant.SECONDARY -> RetroButtonColors.secondary()
        RetroButtonVariant.DANGER -> RetroButtonColors.danger()
        RetroButtonVariant.SUCCESS -> RetroButtonColors.success()
    }
    
    val dimensions = when (size) {
        RetroButtonSize.SMALL -> RetroButtonDimensions.small()
        RetroButtonSize.MEDIUM -> RetroButtonDimensions.medium()
        RetroButtonSize.LARGE -> RetroButtonDimensions.large()
    }
    
    Box(
        modifier = modifier
            .scale(scale)
            .size(dimensions.width, dimensions.height)
            .clip(RoundedCornerShape(dimensions.cornerRadius))
            .background(
                brush = if (enabled) colors.background else colors.disabledBackground
            )
            .border(
                width = dimensions.borderWidth,
                color = if (enabled) colors.border else colors.disabledBorder,
                shape = RoundedCornerShape(dimensions.cornerRadius)
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                isPressed = true
                onClick()
            }
    ) {
        Text(
            text = text,
            color = if (enabled) colors.text else colors.disabledText,
            fontSize = dimensions.fontSize,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

enum class RetroButtonVariant {
    PRIMARY,
    SECONDARY,
    DANGER,
    SUCCESS
}

enum class RetroButtonSize {
    SMALL,
    MEDIUM,
    LARGE
}

data class RetroButtonColors(
    val background: Brush,
    val border: Color,
    val text: Color,
    val disabledBackground: Brush,
    val disabledBorder: Color,
    val disabledText: Color
) {
    companion object {
        fun primary() = RetroButtonColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4CAF50),
                    Color(0xFF2E7D32)
                )
            ),
            border = Color(0xFF1B5E20),
            text = Color.White,
            disabledBackground = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9E9E9E),
                    Color(0xFF757575)
                )
            ),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFFBDBDBD)
        )
        
        fun secondary() = RetroButtonColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF2196F3),
                    Color(0xFF1976D2)
                )
            ),
            border = Color(0xFF0D47A1),
            text = Color.White,
            disabledBackground = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9E9E9E),
                    Color(0xFF757575)
                )
            ),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFFBDBDBD)
        )
        
        fun danger() = RetroButtonColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF44336),
                    Color(0xFFD32F2F)
                )
            ),
            border = Color(0xFFB71C1C),
            text = Color.White,
            disabledBackground = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9E9E9E),
                    Color(0xFF757575)
                )
            ),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFFBDBDBD)
        )
        
        fun success() = RetroButtonColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4CAF50),
                    Color(0xFF388E3C)
                )
            ),
            border = Color(0xFF1B5E20),
            text = Color.White,
            disabledBackground = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF9E9E9E),
                    Color(0xFF757575)
                )
            ),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFFBDBDBD)
        )
    }
}

data class RetroButtonDimensions(
    val width: Dp,
    val height: Dp,
    val cornerRadius: Dp,
    val borderWidth: Dp,
    val fontSize: TextUnit
) {
    companion object {
        fun small() = RetroButtonDimensions(
            width = 80.dp,
            height = 32.dp,
            cornerRadius = 4.dp,
            borderWidth = 1.dp,
            fontSize = 12.sp
        )
        
        fun medium() = RetroButtonDimensions(
            width = 120.dp,
            height = 48.dp,
            cornerRadius = 8.dp,
            borderWidth = 2.dp,
            fontSize = 16.sp
        )
        
        fun large() = RetroButtonDimensions(
            width = 160.dp,
            height = 64.dp,
            cornerRadius = 12.dp,
            borderWidth = 3.dp,
            fontSize = 20.sp
        )
    }
}

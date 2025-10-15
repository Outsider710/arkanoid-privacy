package pl.nandware.arkanoid.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun RetroTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    variant: RetroTextFieldVariant = RetroTextFieldVariant.DEFAULT
) {
    val colors = when (variant) {
        RetroTextFieldVariant.DEFAULT -> RetroTextFieldColors.default()
        RetroTextFieldVariant.PRIMARY -> RetroTextFieldColors.primary()
        RetroTextFieldVariant.SECONDARY -> RetroTextFieldColors.secondary()
    }
    
    Column(
        modifier = modifier
    ) {
        label?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(colors.background)
                .border(
                    width = 2.dp,
                    color = if (enabled) colors.border else colors.disabledBorder,
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                placeholder = placeholder?.let {
                    { Text(text = it) }
                },
                singleLine = singleLine,
                maxLines = maxLines,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                    disabledTextColor = colors.disabledText,
                    focusedPlaceholderColor = colors.placeholder,
                    unfocusedPlaceholderColor = colors.placeholder,
                    disabledPlaceholderColor = colors.disabledPlaceholder
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = if (enabled) colors.text else colors.disabledText
                )
            )
        }
    }
}

enum class RetroTextFieldVariant {
    DEFAULT,
    PRIMARY,
    SECONDARY
}

data class RetroTextFieldColors(
    val background: Brush,
    val border: Color,
    val text: Color,
    val placeholder: Color,
    val disabledBorder: Color,
    val disabledText: Color,
    val disabledPlaceholder: Color
) {
    companion object {
        fun default() = RetroTextFieldColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF424242),
                    Color(0xFF212121)
                )
            ),
            border = Color(0xFF757575),
            text = Color.White,
            placeholder = Color(0xFFBDBDBD),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFF757575),
            disabledPlaceholder = Color(0xFF616161)
        )
        
        fun primary() = RetroTextFieldColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1976D2),
                    Color(0xFF0D47A1)
                )
            ),
            border = Color(0xFF0277BD),
            text = Color.White,
            placeholder = Color(0xFFB3E5FC),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFF757575),
            disabledPlaceholder = Color(0xFF616161)
        )
        
        fun secondary() = RetroTextFieldColors(
            background = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4CAF50),
                    Color(0xFF2E7D32)
                )
            ),
            border = Color(0xFF1B5E20),
            text = Color.White,
            placeholder = Color(0xFFC8E6C9),
            disabledBorder = Color(0xFF424242),
            disabledText = Color(0xFF757575),
            disabledPlaceholder = Color(0xFF616161)
        )
    }
}

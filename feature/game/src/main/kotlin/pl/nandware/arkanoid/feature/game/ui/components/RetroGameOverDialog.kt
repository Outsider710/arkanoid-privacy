package pl.nandware.arkanoid.feature.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.nandware.arkanoid.feature.game.R
import pl.nandware.arkanoid.feature.game.ui.components.RetroButton

/**
 * Dialog Game Over w stylu retro Arkanoid
 */
@Composable
fun RetroGameOverDialog(
    score: Int,
    level: Int,
    timePlayed: Long,
    onPlayAgain: () -> Unit,
    onBackToMenu: () -> Unit,
    onContinue: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF000033))
        .border(4.dp, Color.White)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tytuł GAME OVER
            Text(
                text = "GAME OVER",
                color = Color(0xFFFF0000),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Statystyki
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wynik
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_retro_score),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF00FFFF)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SCORE: ${String.format("%06d", score)}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                
                // Poziom
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_retro_level),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF00FF00)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LEVEL: $level",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                
                // Czas gry
                Text(
                    text = "TIME: ${formatTime(timePlayed)}",
                    color = Color(0xFFCCCCCC),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Przyciski
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // GRAJ PONOWNIE
                RetroButton(
                    onClick = onPlayAgain,
                    text = "GRAJ PONOWNIE",
                    modifier = Modifier.fillMaxWidth(),
                    isPrimary = true,
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_retro_play),
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                )
                
                // KONTYNUUJ (jeśli dostępne)
                if (onContinue != null) {
                    RetroButton(
                        onClick = onContinue,
                        text = "KONTYNUUJ (+1 ŻYCIE)",
                        modifier = Modifier.fillMaxWidth(),
                        isPrimary = false,
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_retro_heart),
                                contentDescription = null,
                                tint = Color.Black
                            )
                        }
                    )
                }
                
                // POWRÓT DO MENU
                RetroButton(
                    onClick = onBackToMenu,
                    text = "POWRÓT DO MENU",
                    modifier = Modifier.fillMaxWidth(),
                    isPrimary = false,
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_retro_back),
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                )
            }
        }
    }
}

private fun formatTime(timeMs: Long): String {
    val seconds = timeMs / 1000
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%02d:%02d", minutes, remainingSeconds)
}

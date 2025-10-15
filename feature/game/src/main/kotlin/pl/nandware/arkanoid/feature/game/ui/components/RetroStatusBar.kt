package pl.nandware.arkanoid.feature.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.nandware.arkanoid.feature.game.R

/**
 * Status bar w stylu retro Arkanoid
 * Wyświetla: 1UP, HIGH SCORE, życia, poziom
 */
@Composable
fun RetroStatusBar(
    score: Int,
    highScore: Int,
    lives: Int,
    level: Int,
    modifier: Modifier = Modifier
) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF000033), // Ciemny niebieski
                            Color(0xFF000066)  // Jeszcze ciemniejszy niebieski
                        )
                    )
                )
        ) {
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Lewa strona - 1UP i wynik
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1UP",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format("%06d", score),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            // Środek - HIGH SCORE
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HIGH SCORE",
                    color = Color(0xFFFF0000),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format("%06d", highScore),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            // Prawa strona - życia i poziom
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Życia
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(lives) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(Color.Red, androidx.compose.foundation.shape.CircleShape)
                        )
                        if (it < lives - 1) {
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Poziom
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color.Green, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = level.toString(),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

package pl.nandware.arkanoid.feature.ranking.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import pl.nandware.arkanoid.feature.ranking.R
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import pl.nandware.arkanoid.core.data.ads.AdManager

@Composable
fun RankingScreen(
    onBackToMenu: () -> Unit = {},
    viewModel: RankingViewModel = koinViewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val adManager: AdManager = koinInject()
    val uiState by viewModel.uiState.collectAsState()
    var glowAnimation by remember { mutableStateOf(0f) }
    
    // Czarny status bar i navigation bar
    LaunchedEffect(Unit) {
        val window = (context as android.app.Activity).window
        window.statusBarColor = Color.Black.toArgb()
        window.navigationBarColor = Color.Black.toArgb()
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onEvent(RankingUiEvent.LoadRanking)

        // Animacja świecenia
        while (true) {
            glowAnimation = 1f
            delay(2000)
            glowAnimation = 0f
            delay(2000)
        }
    }

    val animatedGlow by animateFloatAsState(
        targetValue = glowAnimation,
        animationSpec = tween(2000),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black,
                        Color(0xFF001122),
                        Color(0xFF000000)
                    )
                )
            )
    ) {
        // Tło z efektami retro
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00FFFF).copy(alpha = 0.05f * animatedGlow),
                            Color.Transparent
                        ),
                        radius = 600f
                    )
                )
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(24.dp)
        ) {
            // Header z przyciskiem powrotu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RetroButton(
                    onClick = onBackToMenu,
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_retro_back),
                            contentDescription = "Powrót",
                            tint = Color(0xFF00FFFF),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = "POWRÓT",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tytuł rankingu
            Text(
                text = "RANKING GLOBALNY",
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFF00FFFF),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Najlepsi gracze na świecie",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF00FF00),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        RetroCard {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFF00FFFF),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "ŁADOWANIE RANKINGU...",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFF00FFFF),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                uiState.error != null -> {
                    RetroCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "BŁĄD ŁADOWANIA",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFFF0000),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val error = uiState.error
                            Text(
                                text = error ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF888888),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            RetroButton(
                                onClick = { viewModel.onEvent(RankingUiEvent.LoadRanking) },
                                text = "SPRÓBUJ PONOWNIE",
                                isPrimary = true
                            )
                        }
                    }
                }

                uiState.ranking.isEmpty() -> {
                    RetroCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "BRAK WYNIKÓW",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00FFFF)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Bądź pierwszym graczem w rankingu!",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = Color(0xFF00FF00)
                            )
                        }
                    }
                }

                else -> {
                    // Ranking List
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                    ) {
                        items(uiState.ranking) { entry ->
                            RetroRankingItem(
                                position = entry.position,
                                playerName = entry.user.displayName ?: entry.user.id,
                                score = entry.score.score,
                                level = entry.score.level,
                                timePlayed = entry.score.timePlayed,
                            )
                        }
                    }
                }
            }
        }
        
        // Banner reklamowy na dole ekranu rankingu
        AndroidView(
            factory = { context ->
                adManager.createBannerAd(isMenuBanner = false)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )
        }
    }
}

@Composable
private fun RetroRankingItem(
    position: Int,
    playerName: String,
    score: Int,
    level: Int,
    timePlayed: Long,
) {
    val positionColor = when (position) {
        1 -> Color(0xFFFFD700) // Złoty
        2 -> Color(0xFFC0C0C0) // Srebrny
        3 -> Color(0xFFCD7F32) // Brązowy
        else -> Color(0xFF00FFFF) // Cyan
    }

    RetroCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Position z retro stylem
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                positionColor.copy(alpha = 0.2f),
                                positionColor.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = positionColor,
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$position",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = positionColor,
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            // Player Info
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = playerName.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00FFFF),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "POZIOM $level",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF00FF00),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Score Info
            Column(
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = "$score PTS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF00FF),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTime(timePlayed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF888888),
                )
            }
        }
    }
}

private fun formatTime(timeInMillis: Long): String {
    val seconds = timeInMillis / 1000
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return String.format("%d:%02d", minutes, remainingSeconds)
}

@Composable
private fun RetroCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF111111)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF222222),
                            Color(0xFF111111),
                            Color(0xFF000000)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    color = Color(0xFF00FFFF),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            content()
        }
    }
}

@Composable
private fun RetroButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
    isPrimary: Boolean = false
) {
    val backgroundColor = if (isPrimary) Color(0xFF00FF00) else Color(0xFF00FFFF)
    val textColor = Color.Black

    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = 2.dp,
                color = if (isPrimary) Color(0xFF00FF00) else Color(0xFF00FFFF),
                shape = RoundedCornerShape(8.dp)
            ),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        if (icon != null) {
            Box(modifier = Modifier.size(20.dp)) {
                icon()
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}


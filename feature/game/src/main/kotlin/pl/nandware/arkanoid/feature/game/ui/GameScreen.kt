package pl.nandware.arkanoid.feature.game.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.res.painterResource
import pl.nandware.arkanoid.feature.game.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.koin.compose.koinInject
import pl.nandware.arkanoid.core.data.audio.AudioManager
import pl.nandware.arkanoid.core.data.audio.MusicType
import pl.nandware.arkanoid.core.data.ads.AdManager
import pl.nandware.arkanoid.core.domain.repository.ProfileRepository
import pl.nandware.arkanoid.feature.game.ui.components.RetroButton

@Composable
fun GameScreen(
    onShowRanking: () -> Unit,
    onStartGame: () -> Unit = {},
    onShowSettings: () -> Unit = {},
) {
    val context = LocalContext.current
    val audioManager: AudioManager = koinInject()
    val adManager: AdManager = koinInject()
    val lifecycleOwner = LocalLifecycleOwner.current
    var glowAnimation by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        audioManager.playBackgroundMusic(null, MusicType.MENU)
        onDispose {
            audioManager.stopBackgroundMusic()
        }
    }

    // Obsługa lifecycle - zatrzymaj muzykę gdy apka idzie w tło
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    audioManager.stopBackgroundMusic()
                }
                Lifecycle.Event.ON_RESUME -> {
                    audioManager.playBackgroundMusic(null, MusicType.MENU)
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Czarny status bar i navigation bar
    LaunchedEffect(Unit) {
        val window = (context as android.app.Activity).window
        window.statusBarColor = Color.Black.toArgb()
        window.navigationBarColor = Color.Black.toArgb()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }

    LaunchedEffect(Unit) {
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
                .background(Color(0xFF000033))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header z przyciskiem ustawień - 8-bit style
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onShowSettings,
                    modifier = Modifier.size(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF000033),
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                    shape = RoundedCornerShape(0.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_retro_settings),
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000066))
                    .border(4.dp, Color.White)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color(0xFFFF0000))
                        .border(4.dp, Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.game_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = stringResource(R.string.game_subtitle),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )

                Text(
                    text = stringResource(R.string.game_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFFFFF00),
                    textAlign = TextAlign.Center,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                RetroButton(
                    onClick = onStartGame,
                    text = stringResource(R.string.start_game),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    isPrimary = true,
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_retro_play),
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                )

                RetroButton(
                    onClick = onShowRanking,
                    text = stringResource(R.string.show_ranking),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    isPrimary = false,
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_retro_play),
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                )
            }
        }

        // Banner reklamowy na dole ekranu
        AndroidView(
            factory = { context ->
                adManager.createBannerAd(isMenuBanner = true)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )
        }
    }
}

@Composable
private fun RetroCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(0.dp)
    ) {
        Box(
            modifier = Modifier
                .background(Color(0xFF000033))
                .border(4.dp, Color.White)
                .padding(16.dp)
        ) {
            content()
        }
    }
}


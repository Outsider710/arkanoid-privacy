package pl.nandware.arkanoid.feature.game.ui

import android.opengl.GLSurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import pl.nandware.arkanoid.core.domain.model.GameScore
import pl.nandware.arkanoid.core.domain.repository.AuthRepository
import pl.nandware.arkanoid.core.domain.repository.ScoreRepository
import pl.nandware.arkanoid.core.domain.repository.ProfileRepository
import pl.nandware.arkanoid.core.data.haptic.HapticManager
import pl.nandware.arkanoid.core.data.audio.AudioManager
import pl.nandware.arkanoid.core.data.audio.MusicType
import pl.nandware.arkanoid.core.data.ads.AdManager
import pl.nandware.arkanoid.feature.game.R
import pl.nandware.arkanoid.feature.game.BuildConfig
import pl.nandware.arkanoid.feature.game.opengl.ArkanoidRenderer
import pl.nandware.arkanoid.feature.game.ui.components.RetroStatusBar
import pl.nandware.arkanoid.feature.game.ui.components.RetroGameOverDialog
import pl.nandware.arkanoid.feature.game.ui.components.RetroPauseDialog
import timber.log.Timber

@Composable
fun GamePlayScreen(onBackToMenu: () -> Unit) {
    val context = LocalContext.current
    val activity = context as android.app.Activity
    val scoreRepository: ScoreRepository = koinInject()
    val authRepository: AuthRepository = koinInject()
    val profileRepository: ProfileRepository = koinInject()
    val hapticManager: HapticManager = koinInject()
    val audioManager: AudioManager = koinInject()
    val adManager: AdManager = koinInject()
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var gameStarted by remember { mutableStateOf(true) }
    var score by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(3) }
    var level by remember { mutableStateOf(1) }
    var renderer by remember { mutableStateOf<ArkanoidRenderer?>(null) }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    var currentProfile by remember { mutableStateOf<pl.nandware.arkanoid.core.domain.model.Profile?>(null) }
    var profileLoaded by remember { mutableStateOf(false) }
    var showGameOverDialog by remember { mutableStateOf(false) }
    var finalScore by remember { mutableStateOf(0) }
    var finalTimePlayed by remember { mutableStateOf(0L) }
    var isGameOver by remember { mutableStateOf(false) }
    var shouldSaveScore by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    
    DisposableEffect(Unit) {
        audioManager.stopBackgroundMusic()
        audioManager.resume()
        onDispose {
            audioManager.stopAll()
        }
    }
    
    // Załaduj reklamy przy starcie ekranu
    LaunchedEffect(Unit) {
        adManager.loadInterstitialAd()
        adManager.loadRewardedAd()
    }
    
    // Obsługa lifecycle - zatrzymaj dźwięki gdy apka idzie w tło
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    audioManager.stopAll()
                    isPaused = true
                }
                Lifecycle.Event.ON_RESUME -> {
                    audioManager.resume()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        val window = (context as android.app.Activity).window
        window.statusBarColor = Color.Black.toArgb()
        window.navigationBarColor = Color.Black.toArgb()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        
        try {
            val user = authRepository.getCurrentUser()
            currentUserId = user?.id
            if (currentUserId != null) {
                val userId = currentUserId!!
                currentProfile = profileRepository.getProfile(userId)
                Timber.d("Profile loaded: ${currentProfile?.username}")
            } else {
                currentUserId = "test_user_${System.currentTimeMillis()}"
                Timber.d("No user logged in, using test user")
            }
        } catch (e: Exception) {
            currentUserId = "test_user_${System.currentTimeMillis()}"
            Timber.e(e, "Error loading profile")
        } finally {
            profileLoaded = true
        }
    }

    LaunchedEffect(shouldSaveScore) {
        if (shouldSaveScore) {
            if (currentUserId != null) {
                val gameScore = GameScore(
                    id = "temp",
                    userId = currentUserId!!,
                    score = finalScore,
                    level = renderer?.getLevel() ?: 1,
                    timePlayed = finalTimePlayed
                )
                
                try {
                    scoreRepository.saveScore(gameScore)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            shouldSaveScore = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        if (profileLoaded) {
            Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                LaunchedEffect(isPaused) {
                    while (!isPaused) {
                            score = renderer?.getScore() ?: 0
                            lives = renderer?.getLives() ?: 3
                            level = renderer?.getLevel() ?: 1
                            
                            if (renderer?.isGameOver() == true) {
                                gameStarted = false
                                break
                            }
                            
                            delay(16)
                        }
                    }
                
                // Status Bar w stylu retro
                RetroStatusBar(
                    score = score,
                    highScore = 50000, // TODO: Pobierz z ustawień
                    lives = lives,
                    level = level,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier
                        .padding(start = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showExitDialog = true },
                        modifier = Modifier
                            .size(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF000033),
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                        shape = RoundedCornerShape(0.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(id = R.drawable.ic_retro_close),
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    Button(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier
                            .size(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaused) Color(0xFFFFFF00) else Color(0xFF000033),
                            contentColor = if (isPaused) Color.Black else Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(3.dp, Color.White),
                        shape = RoundedCornerShape(0.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(id = R.drawable.ic_retro_pause),
                            contentDescription = "Pause",
                            tint = if (isPaused) Color.Black else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF000033))
                        .border(
                            width = 2.dp,
                            color = Color.White
                        )
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.hud_score, score),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            letterSpacing = 2.sp
                        )
                    )
                    Text(
                        stringResource(R.string.hud_lives, lives),
                        color = Color(0xFFFF0000),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            letterSpacing = 2.sp
                        )
                    )
                    Text(
                        stringResource(R.string.hud_level, level),
                        color = Color(0xFF00FF00),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            letterSpacing = 2.sp
                        )
                    )
                    
                    val gameTime = remember { mutableStateOf(0L) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            gameTime.value = (System.currentTimeMillis() - (renderer?.getGameStartTime() ?: 0)) / 1000
                            delay(1000)
                        }
                    }
                    Text(
                        stringResource(R.string.hud_time, gameTime.value),
                        color = Color(0xFFFFFF00),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            letterSpacing = 2.sp
                        )
                    )
                }
                
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val gameRenderer = ArkanoidRenderer(hapticManager, audioManager, currentProfile)
                            renderer = gameRenderer
                            
                            gameRenderer.setOnScoreSaved { score, level, timePlayed ->
                                finalScore = score
                                finalTimePlayed = timePlayed
                                isGameOver = true
                                showGameOverDialog = true
                            }
                            
                            GLSurfaceView(ctx).apply {
                                setEGLContextClientVersion(2)
                                setRenderer(gameRenderer)
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                        .pointerInput(isPaused) {
                            if (!isPaused) {
                            detectDragGestures { _, dragAmount ->
                                renderer?.updatePaddle(renderer?.paddleX?.plus(dragAmount.x * 0.001f) ?: 0f)
                                }
                            }
                        }
                            .pointerInput(isPaused) {
                                if (!isPaused) {
                                detectTapGestures { offset ->
                                    val normalizedX = (offset.x / size.width) * 2f - 1f
                                    renderer?.updatePaddle(normalizedX)
                                    }
                                }
                            }
                    )
                }
                
                if (BuildConfig.DEBUG) {
                    DebugMenuOverlay(
                        renderer = renderer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp, start = 8.dp, end = 8.dp)
                    )
                }
            }
        }

        if (isPaused && !showGameOverDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                RetroPauseDialog(
                    score = score,
                    level = level,
                    lives = lives,
                    onResume = { isPaused = false },
                    onBackToMenu = onBackToMenu,
                    modifier = Modifier.padding(32.dp)
                )
            }
        }

        if (showExitDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .background(Color(0xFF000033))
                        .border(4.dp, Color.White)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                        Text(
                        text = stringResource(R.string.exit_dialog_title),
                        fontSize = 28.sp,
                        color = Color.Red,
                            fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                        )
                    
                        Text(
                        text = stringResource(R.string.exit_dialog_message),
                        fontSize = 16.sp,
                        color = Color.White,
                            fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { showExitDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00FF00),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(0.dp),
                            border = androidx.compose.foundation.BorderStroke(4.dp, Color.White)
                        ) {
                        Text(
                                stringResource(R.string.exit_dialog_no),
                                fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp
                            )
                        }
                        
                        Button(
                            onClick = {
                                showExitDialog = false
                                onBackToMenu()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF0000),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(0.dp),
                            border = androidx.compose.foundation.BorderStroke(4.dp, Color.White)
                        ) {
                            Text(
                                stringResource(R.string.exit_dialog_yes),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.sp
                            )
                        }
                    }
                }
            }
        }

        if (showGameOverDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .background(Color(0xFF000033))
                        .border(4.dp, Color.White)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.game_over),
                        fontSize = 32.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                        Text(
                        text = stringResource(R.string.game_over_score),
                        fontSize = 16.sp,
                            color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                        )
                        Text(
                            text = "$finalScore",
                        fontSize = 40.sp,
                        color = Color(0xFFFFFF00),
                        fontWeight = FontWeight.Bold
                    )
                    
                        Spacer(modifier = Modifier.height(8.dp))
                    
                        Text(
                        text = stringResource(R.string.game_over_time, if (isGameOver) (finalTimePlayed / 1000).toInt() else 0),
                        fontSize = 16.sp,
                        color = Color(0xFF00FF00),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Przycisk: Kontynuuj za reklamę (tylko jeśli reklama jest gotowa)
                    if (adManager.isRewardedAdReady()) {
                        Button(
                            onClick = {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewarded = {
                                        // Daj graczowi dodatkowe życie!
                                        renderer?.debugAddLife()
                                        showGameOverDialog = false
                                        isGameOver = false
                                        isPaused = false
                                        Timber.d("🎁 Player rewarded with extra life!")
                                    },
                                    onAdDismissed = {
                                        // Reklama zamknięta
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(0.dp),
                            border = androidx.compose.foundation.BorderStroke(4.dp, Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                "📺 KONTYNUUJ (+1 ŻYCIE)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    Button(
                        onClick = {
                            showGameOverDialog = false
                            gameStarted = false
                            renderer?.resetGame()
                            shouldSaveScore = true
                            
                            // Pokaż interstitial przed powrotem do menu
                            adManager.showInterstitialAd(activity) {
                                onBackToMenu()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(0.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            stringResource(R.string.game_over_continue),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebugMenuOverlay(
    renderer: ArkanoidRenderer?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color(0xFF000033))
            .border(2.dp, Color(0xFF00FF00))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.debug_menu_title),
            color = Color(0xFF00FF00),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        
        DebugButton(
            text = stringResource(R.string.debug_level_up),
            onClick = { renderer?.debugLevelUp() }
        )
        
        DebugButton(
            text = stringResource(R.string.debug_add_ball),
            onClick = { renderer?.debugAddBall() }
        )
        
        DebugButton(
            text = stringResource(R.string.debug_add_life),
            onClick = { renderer?.debugAddLife() }
        )
        
        DebugButton(
            text = stringResource(R.string.debug_remove_life),
            onClick = { renderer?.debugRemoveLife() }
        )
    }
}

@Composable
private fun DebugButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(50.dp)
            .height(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00FF00)
        ),
        contentPadding = PaddingValues(2.dp),
        shape = RoundedCornerShape(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black)
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}


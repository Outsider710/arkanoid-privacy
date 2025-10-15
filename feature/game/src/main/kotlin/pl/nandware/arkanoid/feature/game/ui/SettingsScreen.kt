package pl.nandware.arkanoid.feature.game.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import pl.nandware.arkanoid.feature.game.R
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.nandware.arkanoid.core.domain.model.GameDifficulty
import pl.nandware.arkanoid.core.domain.model.Profile
import pl.nandware.arkanoid.core.domain.model.UserSettings
import pl.nandware.arkanoid.feature.game.ui.components.RetroButton

@Composable
fun SettingsScreen(
    profile: Profile?,
    onBack: () -> Unit,
    onUpdateProfile: (Profile) -> Unit,
    onLogout: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var soundEnabled by remember { mutableStateOf(profile?.settings?.soundEnabled ?: true) }
    var vibrationEnabled by remember { mutableStateOf(profile?.settings?.vibrationEnabled ?: true) }
    var difficulty by remember { mutableStateOf(profile?.settings?.difficulty ?: GameDifficulty.MEDIUM) }
    var musicEnabled by remember { mutableStateOf(profile?.settings?.musicEnabled ?: true) }
    var selectedLanguage by remember { mutableStateOf(profile?.settings?.language) }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .background(Color(0xFF000033)) // Ciemny niebieski 8-bit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header z przyciskiem powrotu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RetroButton(
                    onClick = onBack,
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_retro_back),
                            contentDescription = "Powrót",
                            tint = Color(0xFF00FFFF),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = stringResource(R.string.back),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tytuł - 8-bit pixel style
            Text(
                text = stringResource(R.string.settings_title).uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Karta z ustawieniami - 8-bit pixel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000066))
                    .border(4.dp, Color.White)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Ustawienia dźwięku
                SettingsSection(
                    title = stringResource(R.string.settings_sound),
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_retro_sound),
                            contentDescription = "Dźwięk",
                            tint = Color(0xFF00FF00),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                ) {
                    SettingItem(
                        title = stringResource(R.string.settings_sound_effects),
                        subtitle = stringResource(R.string.settings_sound_effects_desc),
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_retro_sound),
                                contentDescription = "Dźwięk",
                                tint = Color(0xFF00FFFF),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it }
                    )

                    SettingItem(
                        title = stringResource(R.string.settings_music),
                        subtitle = stringResource(R.string.settings_music_desc),
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_retro_music),
                                contentDescription = "Muzyka",
                                tint = Color(0xFF00FFFF),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        checked = musicEnabled,
                        onCheckedChange = { musicEnabled = it }
                    )
                }

                // Ustawienia wibracji
                SettingsSection(
                    title = stringResource(R.string.settings_vibration),
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_retro_vibration),
                            contentDescription = "Wibracja",
                            tint = Color(0xFF00FF00),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                ) {
                    SettingItem(
                        title = stringResource(R.string.settings_vibrations),
                        subtitle = stringResource(R.string.settings_vibration_desc),
                        icon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_retro_vibration),
                                contentDescription = "Wibracja",
                                tint = Color(0xFF00FFFF),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        checked = vibrationEnabled,
                        onCheckedChange = { vibrationEnabled = it }
                    )
                }

                // Poziom trudności
                SettingsSection(
                    title = stringResource(R.string.settings_difficulty),
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_retro_settings),
                            contentDescription = "Ustawienia",
                            tint = Color(0xFF00FF00),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                ) {
                        DifficultySelector(
                        selectedDifficulty = difficulty,
                        onDifficultySelected = { difficulty = it }
                    )
                }
                
                SettingsSection(
                    title = stringResource(R.string.settings_language),
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_retro_settings),
                            contentDescription = "Language",
                            tint = Color(0xFF00FFFF),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                ) {
                    LanguageSelector(
                        selectedLanguage = selectedLanguage,
                        onLanguageSelected = { selectedLanguage = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Przycisk zapisz - 8-bit pixel
            Button(
                onClick = {
                    val updatedProfile = profile?.copy(
                        settings = UserSettings(
                            soundEnabled = soundEnabled,
                            musicEnabled = musicEnabled,
                            vibrationEnabled = vibrationEnabled,
                            difficulty = difficulty,
                            language = selectedLanguage
                        )
                    )
                    if (updatedProfile != null) {
                        onUpdateProfile(updatedProfile)
                    }
                    
                    val prefs = context.getSharedPreferences("arkanoid_prefs", android.content.Context.MODE_PRIVATE)
                    prefs.edit().putString("app_language", selectedLanguage).apply()
                    
                    if (selectedLanguage != null) {
                        val locale = java.util.Locale(selectedLanguage!!)
                        java.util.Locale.setDefault(locale)
                        val config = context.resources.configuration
                        config.setLocale(locale)
                        context.createConfigurationContext(config)
                    }
                    
                    (context as? android.app.Activity)?.recreate()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00FF00),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(0.dp),
                border = androidx.compose.foundation.BorderStroke(4.dp, Color.White)
            ) {
                Text(
                    stringResource(R.string.settings_save).uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Przycisk wyloguj - tylko jeśli użytkownik jest zalogowany
            if (profile != null) {
                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF0000),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(0.dp),
                    border = androidx.compose.foundation.BorderStroke(4.dp, Color.White)
                ) {
                    Text(
                        stringResource(R.string.settings_logout).uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.size(24.dp)) {
                icon()
            }
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFFFFF00),
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        content()
    }
}

@Composable
private fun SettingItem(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(modifier = Modifier.size(20.dp)) {
                icon()
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCCCCCC)
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF00FF00),
                checkedTrackColor = Color(0xFF006600),
                uncheckedThumbColor = Color(0xFFFF0000),
                uncheckedTrackColor = Color(0xFF660000)
            )
        )
    }
}

@Composable
private fun DifficultySelector(
    selectedDifficulty: GameDifficulty,
    onDifficultySelected: (GameDifficulty) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GameDifficulty.values().forEach { difficulty ->
            val isSelected = difficulty == selectedDifficulty
            val animatedAlpha by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.6f,
                animationSpec = tween(200),
                label = "difficulty_alpha"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDifficultySelected(difficulty) }
                    .background(if (isSelected) Color(0xFF00FF00) else Color(0xFF000066))
                    .border(
                        width = if (isSelected) 4.dp else 2.dp,
                        color = Color.White
                    )
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = when (difficulty) {
                            GameDifficulty.EASY -> "EASY"
                            GameDifficulty.MEDIUM -> "MEDIUM"
                            GameDifficulty.HARD -> "HARD"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSelected) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    if (isSelected) {
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = ">>",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RetroCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // 8-bit pixel card
    Box(
        modifier = modifier
            .background(Color(0xFF000066))
            .border(4.dp, Color.White)
    ) {
        content()
    }
}

@Composable
private fun LanguageSelector(
    selectedLanguage: String?,
    onLanguageSelected: (String?) -> Unit
) {
    val languages = listOf(
        null to "System",
        "pl" to "Polski",
        "en" to "English",
        "de" to "Deutsch",
        "fr" to "Français",
        "es" to "Español",
        "it" to "Italiano",
        "pt" to "Português",
        "ja" to "日本語"
    )
    
    var isExpanded by remember { mutableStateOf(false) }
    val selectedName = languages.find { it.first == selectedLanguage }?.second ?: "System"
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded }
                .background(Color(0xFF000066))
                .border(4.dp, Color.White)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🌐",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = selectedName,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                
                Text(
                    text = if (isExpanded) "▲" else "▼",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF00FF00),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        if (isExpanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000033))
                    .border(3.dp, Color(0xFF00FF00))
                    .padding(8.dp)
            ) {
                languages.forEach { (code, name) ->
                    val isSelected = code == selectedLanguage
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLanguageSelected(code)
                                isExpanded = false
                            }
                            .background(if (isSelected) Color(0xFF00FF00) else Color(0xFF000066))
                            .border(
                                width = 2.dp,
                                color = if (isSelected) Color.White else Color(0xFF666666)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) Color.Black else Color.White,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 1.sp
                            )
                            
                            if (isSelected) {
                                Text(
                                    text = "✓",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



package pl.nandware.arkanoid.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import pl.nandware.arkanoid.app.navigation.ArkanoidNavigation
import pl.nandware.arkanoid.app.ui.theme.ArkanoidTheme
import pl.nandware.arkanoid.core.data.session.SessionManager
import org.koin.android.ext.android.inject
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val sessionManager: SessionManager by inject()
    
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(updateLocale(newBase))
    }
    
    private fun updateLocale(context: Context): Context {
        val prefs = context.getSharedPreferences("arkanoid_prefs", Context.MODE_PRIVATE)
        val languageCode = prefs.getString("app_language", null)
        
        if (languageCode != null) {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            val config = context.resources.configuration
            config.setLocale(locale)
            return context.createConfigurationContext(config)
        }
        return context
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen (for Android 12+ API)
        installSplashScreen()
        
        // Switch from splash theme to main theme (for older Android versions)
        setTheme(R.style.Theme_Arkanoid)
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ArkanoidTheme {
                val statusBarColor = Color.Black
                val navigationBarColor = Color.Black

                SideEffect {
                    window.statusBarColor = statusBarColor.toArgb()
                    window.navigationBarColor = navigationBarColor.toArgb()

                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = false
                        isAppearanceLightNavigationBars = false
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ArkanoidNavigation()
                }
            }
        }
    }
}


package pl.nandware.arkanoid.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.koin.compose.koinInject
import pl.nandware.arkanoid.core.data.session.SessionManager
import pl.nandware.arkanoid.feature.auth.ui.AuthScreen
import pl.nandware.arkanoid.feature.auth.ui.SignUpScreen
import pl.nandware.arkanoid.feature.game.ui.GamePlayScreen
import pl.nandware.arkanoid.feature.game.ui.GameScreen
import pl.nandware.arkanoid.feature.game.ui.SettingsScreen
import pl.nandware.arkanoid.feature.ranking.ui.RankingScreen
import timber.log.Timber

@Composable
fun ArkanoidNavigation(
    navController: NavHostController = rememberNavController()
) {
    val sessionManager: SessionManager = koinInject()
    
    val startDestination = if (sessionManager.isLoggedIn()) {
        Screen.Game.route
    } else {
        Screen.Auth.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                }
            )
        }
        
        composable(Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Screen.Game.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Game.route) {
            GameScreen(
                onShowRanking = {
                    navController.navigate(Screen.Ranking.route)
                },
                onStartGame = {
                    navController.navigate(Screen.GamePlay.route)
                },
                onShowSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        
        composable(Screen.GamePlay.route) {
            GamePlayScreen(
                onBackToMenu = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Ranking.route) {
            RankingScreen(
                onBackToMenu = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Settings.route) {
            val authRepository: pl.nandware.arkanoid.core.domain.repository.AuthRepository = koinInject()
            val profileRepository: pl.nandware.arkanoid.core.domain.repository.ProfileRepository = koinInject()
            
            var currentProfile by remember { mutableStateOf<pl.nandware.arkanoid.core.domain.model.Profile?>(null) }
            
            LaunchedEffect(Unit) {
                try {
                    val user = authRepository.getCurrentUser()
                    if (user != null) {
                        currentProfile = profileRepository.getProfile(user.id)
                        Timber.d("Profile loaded: ${currentProfile?.displayName}")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error loading profile")
                }
            }
            
            SettingsScreen(
                profile = currentProfile,
                onBack = {
                    navController.popBackStack()
                },
                onUpdateProfile = { updatedProfile ->
                    kotlinx.coroutines.GlobalScope.launch {
                        try {
                            profileRepository.updateProfile(updatedProfile)
                            currentProfile = updatedProfile
                            Timber.d("Profile updated successfully")
                        } catch (e: Exception) {
                            Timber.e(e, "Error updating profile")
                        }
                    }
                },
                onLogout = {
                    kotlinx.coroutines.GlobalScope.launch {
                        try {
                            Timber.d("Logging out user...")
                            authRepository.signOut()
                            sessionManager.clearSession()
                            Timber.d("User logged out successfully")
                            
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        } catch (e: Exception) {
                            Timber.e(e, "Error during logout")
                        }
                    }
                }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object SignUp : Screen("signup")
    object Game : Screen("game")
    object GamePlay : Screen("gameplay")
    object Ranking : Screen("ranking")
    object Settings : Screen("settings")
}


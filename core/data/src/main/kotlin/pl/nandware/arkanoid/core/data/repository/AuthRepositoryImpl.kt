package pl.nandware.arkanoid.core.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import pl.nandware.arkanoid.core.data.session.SessionManager
import pl.nandware.arkanoid.core.domain.model.User
import pl.nandware.arkanoid.core.domain.model.Profile
import pl.nandware.arkanoid.core.domain.repository.AuthRepository
import pl.nandware.arkanoid.core.domain.repository.ProfileRepository

class AuthRepositoryImpl constructor(
    private val firebaseAuth: FirebaseAuth,
    private val sessionManager: SessionManager,
    private val profileRepository: ProfileRepository,
) : AuthRepository {
    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                // Zapisz sesję użytkownika
                sessionManager.saveUserId(firebaseUser.uid)
                
                // Sprawdź czy użytkownik ma profil, jeśli nie - utwórz go
                val existingProfile = profileRepository.getProfile(firebaseUser.uid)
                if (existingProfile == null) {
                    val username = firebaseUser.displayName ?: email.substringBefore("@")
                    val profile = Profile(
                        id = firebaseUser.uid,
                        username = username,
                        displayName = firebaseUser.displayName,
                        photoUrl = firebaseUser.photoUrl?.toString()
                    )
                    profileRepository.createProfile(profile)
                }
                
                Result.success(firebaseUser.toUser())
            } else {
                Result.failure(Exception("Sign in failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String?,
    ): Result<User> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                // Ustaw nazwę użytkownika jeśli podana
                if (!displayName.isNullOrBlank()) {
                    val profileUpdates =
                        UserProfileChangeRequest.Builder()
                            .setDisplayName(displayName)
                            .build()
                    firebaseUser.updateProfile(profileUpdates).await()
                }

                // Zapisz sesję użytkownika
                sessionManager.saveUserId(firebaseUser.uid)
                
                // Utwórz profil użytkownika w Firestore
                val username = displayName ?: email.substringBefore("@")
                val profile = Profile(
                    id = firebaseUser.uid,
                    username = username,
                    displayName = displayName,
                    photoUrl = firebaseUser.photoUrl?.toString()
                )
                
                profileRepository.createProfile(profile)
                
                Result.success(firebaseUser.toUser())
            } else {
                Result.failure(Exception("Sign up failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            firebaseAuth.signOut()
            // Wyczyść sesję
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): User? {
        val firebaseUser = firebaseAuth.currentUser
        return if (firebaseUser != null) {
            // Sprawdź czy użytkownik nadal istnieje w Firebase Auth
            try {
                // Odśwież token aby sprawdzić czy użytkownik nadal istnieje
                firebaseUser.getIdToken(true).await()
                firebaseUser.toUser()
            } catch (e: Exception) {
                // Użytkownik nie istnieje lub token jest nieprawidłowy
                println("AuthRepository: User no longer exists, clearing session")
                sessionManager.clearSession()
                null
            }
        } else {
            // Brak użytkownika w Firebase Auth, wyczyść sesję
            sessionManager.clearSession()
            null
        }
    }

    override fun getCurrentUserFlow(): Flow<User?> =
        callbackFlow {
            val listener =
                FirebaseAuth.AuthStateListener { auth ->
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        try {
                            // Sprawdź czy użytkownik nadal istnieje
                            firebaseUser.getIdToken(false).addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    trySend(firebaseUser.toUser())
                                } else {
                                    println("AuthRepository: User token invalid, clearing session")
                                    sessionManager.clearSession()
                                    trySend(null)
                                }
                            }
                        } catch (e: Exception) {
                            println("AuthRepository: Error checking user token: ${e.message}")
                            sessionManager.clearSession()
                            trySend(null)
                        }
                    } else {
                        sessionManager.clearSession()
                        trySend(null)
                    }
                }
            firebaseAuth.addAuthStateListener(listener)
            awaitClose { firebaseAuth.removeAuthStateListener(listener) }
        }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserProfile(
        displayName: String?,
        photoUrl: String?,
    ): Result<User> {
        return try {
            val user = firebaseAuth.currentUser
            if (user != null) {
                val profileUpdates =
                    UserProfileChangeRequest.Builder()
                        .apply {
                            displayName?.let { setDisplayName(it) }
                            photoUrl?.let { setPhotoUri(Uri.parse(it)) }
                        }
                        .build()

                user.updateProfile(profileUpdates).await()
                Result.success(user.toUser())
            } else {
                Result.failure(Exception("No user logged in"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun FirebaseUser.toUser(): User {
        return User(
            id = uid,
            email = email ?: "",
            displayName = displayName,
            photoUrl = photoUrl?.toString(),
        )
    }
    
}

package pl.nandware.arkanoid.core.domain.repository

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.User

interface AuthRepository {
    suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<User>

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String? = null,
    ): Result<User>

    suspend fun signOut(): Result<Unit>

    suspend fun getCurrentUser(): User?

    fun getCurrentUserFlow(): Flow<User?>

    suspend fun resetPassword(email: String): Result<Unit>

    suspend fun updateUserProfile(
        displayName: String?,
        photoUrl: String?,
    ): Result<User>
}

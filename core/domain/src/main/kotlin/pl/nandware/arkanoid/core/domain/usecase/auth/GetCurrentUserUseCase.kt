package pl.nandware.arkanoid.core.domain.usecase.auth

import kotlinx.coroutines.flow.Flow
import pl.nandware.arkanoid.core.domain.model.User
import pl.nandware.arkanoid.core.domain.repository.AuthRepository

class GetCurrentUserUseCase constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): User? = authRepository.getCurrentUser()

    fun getCurrentUserFlow(): Flow<User?> = authRepository.getCurrentUserFlow()
}

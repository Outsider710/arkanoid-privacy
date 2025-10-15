package pl.nandware.arkanoid.core.domain.usecase.auth

import pl.nandware.arkanoid.core.domain.repository.AuthRepository

class SignInUseCase constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
    ) = authRepository.signInWithEmail(email, password)
}

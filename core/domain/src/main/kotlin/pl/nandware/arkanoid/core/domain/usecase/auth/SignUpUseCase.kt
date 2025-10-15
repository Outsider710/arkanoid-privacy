package pl.nandware.arkanoid.core.domain.usecase.auth

import pl.nandware.arkanoid.core.domain.repository.AuthRepository

class SignUpUseCase constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        displayName: String? = null,
    ) = authRepository.signUpWithEmail(email, password, displayName)
}

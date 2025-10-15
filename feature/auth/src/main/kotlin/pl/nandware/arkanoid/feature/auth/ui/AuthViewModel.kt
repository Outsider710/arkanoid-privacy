package pl.nandware.arkanoid.feature.auth.ui

import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import pl.nandware.arkanoid.core.domain.usecase.auth.GetCurrentUserUseCase
import pl.nandware.arkanoid.core.domain.usecase.auth.SignInUseCase
import pl.nandware.arkanoid.core.domain.usecase.auth.SignUpUseCase
import pl.nandware.arkanoid.core.presentation.BaseViewModel

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
    val error: String? = null,
    val email: String = "",
    val password: String = "",
)

sealed class AuthUiEvent {
    data class EmailChanged(val email: String) : AuthUiEvent()

    data class PasswordChanged(val password: String) : AuthUiEvent()

    object SignIn : AuthUiEvent()

    object SignUp : AuthUiEvent()

    data class SignUpWithName(val displayName: String) : AuthUiEvent()

    object SignOut : AuthUiEvent()

    object ClearError : AuthUiEvent()
}

class AuthViewModel : BaseViewModel<AuthUiState, AuthUiEvent>(), KoinComponent {
    private val signInUseCase: SignInUseCase by inject()
    private val signUpUseCase: SignUpUseCase by inject()
    private val getCurrentUserUseCase: GetCurrentUserUseCase by inject()

    override fun createInitialState(): AuthUiState = AuthUiState()

    override fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.EmailChanged -> {
                updateState { copy(email = event.email) }
            }
            is AuthUiEvent.PasswordChanged -> {
                updateState { copy(password = event.password) }
            }
            AuthUiEvent.SignIn -> {
                signIn()
            }
            AuthUiEvent.SignUp -> {
                signUp(null)
            }
            is AuthUiEvent.SignUpWithName -> {
                signUp(event.displayName)
            }
            AuthUiEvent.SignOut -> {
                signOut()
            }
            AuthUiEvent.ClearError -> {
                updateState { copy(error = null) }
            }
        }
    }

    private fun signIn() {
        val email = uiState.value.email
        val password = uiState.value.password

        if (email.isBlank() || password.isBlank()) {
            updateState { copy(error = "All fields are required") }
            return
        }

        updateState { copy(isLoading = true, error = null) }

        launch {
            signInUseCase(email, password)
                .onSuccess {
                    updateState { copy(isLoading = false, isSignedIn = true) }
                }
                .onFailure { exception ->
                    updateState {
                        copy(
                            isLoading = false,
                            error = exception.message ?: "Sign in failed",
                        )
                    }
                }
        }
    }

    private fun signUp(displayName: String?) {
        val email = uiState.value.email
        val password = uiState.value.password

        if (email.isBlank() || password.isBlank()) {
            updateState { copy(error = "All fields are required") }
            return
        }

        updateState { copy(isLoading = true, error = null) }

        launch {
            signUpUseCase(email, password, displayName)
                .onSuccess {
                    updateState { copy(isLoading = false, isSignedIn = true) }
                }
                .onFailure { exception ->
                    updateState {
                        copy(
                            isLoading = false,
                            error = exception.message ?: "Sign up failed",
                        )
                    }
                }
        }
    }

    private fun signOut() {
        // Implementation will be added when we have the sign out use case
        updateState { copy(isSignedIn = false) }
    }
}

package pl.nandware.arkanoid.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel<UiState, UiEvent> : ViewModel() {
    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    protected fun updateState(update: UiState.() -> UiState) {
        _uiState.value = _uiState.value.update()
    }

    protected fun setState(newState: UiState) {
        _uiState.value = newState
    }

    protected fun launch(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    protected open fun handleError(exception: Exception) {
        // Override in subclasses to handle specific errors
    }

    abstract fun createInitialState(): UiState

    abstract fun onEvent(event: UiEvent)
}

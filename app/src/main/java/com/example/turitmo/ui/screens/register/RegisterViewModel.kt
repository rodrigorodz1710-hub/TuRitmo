package com.example.turitmo.ui.screens.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.turitmo.data.local.UserPreferences
import com.example.turitmo.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val authError: String? = null,
    val isRegisterSuccess: Boolean = false,
    val successMessage: String? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update {
            it.copy(email = email, emailError = null, authError = null)
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update {
            it.copy(password = password, passwordError = null, authError = null)
        }
    }

    fun register() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password.trim()

        var hasError = false
        var emailError: String? = null
        var passwordError: String? = null

        if (email.isEmpty()) {
            emailError = "Escribe tu correo electrónico."
            hasError = true
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Formato de correo electrónico inválido."
            hasError = true
        }

        if (password.isEmpty()) {
            passwordError = "Escribe tu contraseña."
            hasError = true
        } else if (password.length < 8) {
            passwordError = "La contraseña debe tener al menos 8 caracteres."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authError = null) }

        viewModelScope.launch {
            val result = authRepository.register(email, password)
            if (result.isSuccess) {
                authRepository.currentUserId?.let { userId ->
                    userPreferences.saveUserSession(userId, email)
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRegisterSuccess = true,
                        successMessage = "Registro completado"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = result.exceptionOrNull()?.message ?: "Error al registrar la cuenta."
                    )
                }
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val userPreferences: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RegisterViewModel(authRepository, userPreferences) as T
        }
    }
}
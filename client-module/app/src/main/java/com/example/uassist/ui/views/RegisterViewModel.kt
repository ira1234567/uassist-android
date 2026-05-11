package com.example.uassist.ui.views

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.repo.AuthRepository
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onEmailChange(newValue: String) {
        _state.update {
            it.copy(
                email = newValue,
                emailError = null
            )
        }
    }

    fun onPasswordChange(newValue: String) {
        _state.update {
            it.copy(
                password = newValue,
                passwordError = null
            )
        }
    }

    fun onSubmitPasswordChange(newValue: String) {
        _state.update {
            it.copy(
                submitPassword = newValue,
                submitError = null
            )
        }
    }

    fun onRegisterClick(){
        val currentState = _state.value
        var isValid = true
        if (currentState.email.isBlank()) {
            _state.update { it.copy(emailError = "Введіть пошту") }
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(currentState.email).matches()) {
            _state.update { it.copy(emailError = "Невірний формат пошти") }
            isValid = false
        }
        if (currentState.password.length < 6) {
            _state.update { it.copy(passwordError = "Мінімум 6 символів") }
            isValid = false
        }
        if (currentState.password != currentState.submitPassword) {
            _state.update { it.copy(submitError = "Паролі не співпадають") }
            isValid = false
        }
        if (!isValid) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, generalError = null) }
            repository.register(currentState.email, currentState.password)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { error ->
                    val message = when (error) {
                        is FirebaseAuthUserCollisionException -> {
                            "Користувач з такою поштою вже існує"
                        }
                        else -> error.localizedMessage ?: "Сталася помилка"
                    }

                    _state.update {
                        it.copy(isLoading = false, generalError = message)
                    }
                }

        }
    }
    fun resetError() {
        _state.update { it.copy(generalError = null) }
    }
    data class RegisterUiState(
        val email: String = "",
        val emailError: String? = null,
        val password: String = "",
        val passwordError: String? = null,
        val submitPassword: String = "",
        val submitError: String? = null,
        val isLoading: Boolean = false,
        val isSuccess: Boolean = false,
        val generalError: String? = null
    )
}
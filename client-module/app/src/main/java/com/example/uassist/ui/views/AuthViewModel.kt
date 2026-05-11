package com.example.uassist.ui.views

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.repo.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel(){

    fun onEmailChange(newValue: String) {
        _state.update {
            it.copy(
                email = newValue,
               // emailError = null
            )
        }
    }

    fun onPasswordChange(newValue: String) {
        _state.update {
            it.copy(
                password = newValue,
              //  passwordError = null
            )
        }
    }
    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    private val _effect = Channel<LoginEffect>()
    val effect = _effect.receiveAsFlow()

    fun onLoginClick() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.login(_state.value.email, _state.value.password)
                .onSuccess { user ->
                    _state.update { it.copy(isLoading = false) }

                    if (user.city == null) {
                        _effect.send(LoginEffect.NavigateToSelectCity)
                    } else {
                        _effect.send(LoginEffect.NavigateToHome)
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false) }
                    _effect.send(LoginEffect.ShowError(e.message ?: "Error"))
                }
        }
    }


    data class LoginUiState(
        val email: String = "",
        val password: String = "",
        val isLoading: Boolean = false
    )


    sealed interface LoginEffect {
        data object NavigateToHome : LoginEffect
        data object NavigateToSelectCity : LoginEffect
        data class ShowError(val message: String) : LoginEffect
    }
}
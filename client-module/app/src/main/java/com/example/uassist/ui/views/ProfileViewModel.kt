package com.example.uassist.ui.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.remote.dto.UserProfileDto
import com.example.uassist.repo.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val userWithCity = userDao.getUserProfile().first()
            userWithCity?.user?.let { user ->
                _state.update { it.copy(
                    name = user.name ?: "",
                    phone = user.phone ?: "",
                    vpoNumber = user.vpoNumber ?: ""
                ) }
            }
        }
    }

    fun onNameChange(v: String) = _state.update { it.copy(name = v) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v) }
    fun onVpoChange(v: String) = _state.update { it.copy(vpoNumber = v) }

    fun saveChanges() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val updateDto = UserProfileDto(
                name = _state.value.name,
                phone = _state.value.phone,
                vpoNumber = _state.value.vpoNumber
            )

            repository.updateProfile(updateDto)
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = "Не вдалося зберегти") }
                }
        }
    }

    data class ProfileUiState(
        val name: String = "",
        val phone: String = "",
        val vpoNumber: String = "",
        val isLoading: Boolean = false,
        val error: String? = null
    )
}
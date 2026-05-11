package com.example.uassist.ui.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.remote.dto.CityDto
import com.example.uassist.repo.CityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CityViewModel @Inject constructor(
    private val cityRepository: CityRepository
) : ViewModel() {

    private val _state = MutableStateFlow<CityUiState>(CityUiState.Loading)
    val state = _state.asStateFlow()

    private val _effect = Channel<CityEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        loadCities()
    }

    fun loadCities() {
        viewModelScope.launch {
            _state.value = CityUiState.Loading

            cityRepository.getRemoteCities()
                .onSuccess { list ->
                    _state.value = CityUiState.Success(list)
                }
                .onFailure { error ->
                    _state.value = CityUiState.Error(error.message ?: "Помилка завантаження")
                }
        }
    }

    fun onCitySelected(city: CityDto) {
        viewModelScope.launch {
            cityRepository.saveSelectedCity(city)
                .onSuccess {
                    _effect.send(CityEffect.NavigateToHome)
                }
                .onFailure {
                }
        }
    }
}

sealed interface CityUiState {
    object Loading : CityUiState
    data class Success(val cities: List<CityDto>) : CityUiState
    data class Error(val message: String) : CityUiState
}

sealed interface CityEffect {
    object NavigateToHome : CityEffect
}
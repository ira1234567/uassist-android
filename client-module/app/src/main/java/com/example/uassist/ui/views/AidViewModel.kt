package com.example.uassist.ui.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.remote.dto.AidOfferResponse
import com.example.uassist.data.remote.dto.PickupPointDto
import com.example.uassist.repo.AidRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AidViewModel @Inject constructor(
    private val repository: AidRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _state = MutableStateFlow(AidUiState())
    val state = _state.asStateFlow()

    val userProfile = userDao.getUserProfile()

    init { loadOffers() }

    fun loadOffers() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }
            repository.getOffers().onSuccess { list ->
                _state.update { it.copy(offers = list, isLoading = false, isRefreshing = false) }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, isRefreshing = false, error = e.message) }
            }
        }
    }

    fun selectCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun loadPoints(offerId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingPoints = true) }
            repository.getPoints(offerId).onSuccess { list ->
                _state.update { it.copy(points = list, isLoadingPoints = false) }
            }
        }
    }

    fun applyForAid(offerId: Long, pointId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.applyForAid(offerId, pointId).onSuccess {
                loadOffers()
            }
        }
    }
}

data class AidUiState(
    val offers: List<AidOfferResponse> = emptyList(),
    val categories: List<String> = listOf("Всі", "Харчування", "Медицина", "Одяг", "Інше"),
    val selectedCategory: String = "Всі",
    val isLoading: Boolean = false,
    val points: List<PickupPointDto> = emptyList(),
    val isLoadingPoints: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
)
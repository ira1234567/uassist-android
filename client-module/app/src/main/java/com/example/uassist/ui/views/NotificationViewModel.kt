package com.example.uassist.ui.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.local.UserPreferences
import com.example.uassist.data.remote.dto.AidApplicationResponse
import com.example.uassist.repo.AidRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
    class NotificationViewModel @Inject constructor(
    private val repository: AidRepository,
    private val userPreferences: UserPreferences
    ) : ViewModel() {

        private val _state = MutableStateFlow(NotificationUiState())
        val state = _state.asStateFlow()

        init {
            loadNotifications()
        }

        fun loadNotifications() {
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true) }

                repository.getMyApplications()
                    .onSuccess { list ->
                        _state.update { it.copy(notifications = list, isLoading = false) }
                    }
                    .onFailure { e ->
                        _state.update { it.copy(isLoading = false, error = e.message) }
                    }
            }
        }

    fun markAsSeen(notifications: List<AidApplicationResponse>) {
        viewModelScope.launch {
            val lastUpdated = notifications.maxOfOrNull { it.updatedAt } ?: return@launch
            userPreferences.updateNotificationSeenTime(lastUpdated)
        }
    }
    data class NotificationUiState(
        val notifications: List<AidApplicationResponse> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )
}
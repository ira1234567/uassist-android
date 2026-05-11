package com.example.uassist.ui.views

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.local.UserPreferences
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.repo.AidRepository
import com.example.uassist.repo.AuthRepository
import com.example.uassist.ui.screens.routes.Screen
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject


@HiltViewModel
class MainViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: AuthRepository,
    private val userPreferences: UserPreferences,
    private val r: AidRepository
) : ViewModel() {

    val currentUserName: StateFlow<String?> = repository.getUserProfile()
        .map{ it?.user?.name }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val hasNewNotifications: StateFlow<Boolean> = userPreferences.lastNotificationDate
        .flatMapLatest { lastSeen: LocalDateTime ->
            flow {
                while (true) {
                    val result = r.getMyApplications()
                    val apps = result.getOrNull() ?: emptyList()
                    val hasNew = apps.any { app ->
                        LocalDateTime.parse(app.updatedAt).isAfter(lastSeen)
                    }
                    emit(hasNew)
                    delay(5000)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )


    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination = _startDestination.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        checkUserStatus()
    }

    private fun checkUserStatus() {
        viewModelScope.launch {
            val user = auth.currentUser

            if (user == null) {
                _startDestination.value = Screen.Login.route
            } else {
                val response = repository.silentLogin()

                if (response.isSuccess) {
                    val userDto = response.getOrNull()

                    if (userDto?.city == null) {
                        _startDestination.value = Screen.City.route
                    } else {
                        _startDestination.value = Screen.News.route
                    }
                } else {
                    _startDestination.value = Screen.Login.route
                }
            }
            _isLoading.value = false
        }
    }
}
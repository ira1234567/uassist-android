package com.example.uassist.ui.views

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.local.entities.City
import com.example.uassist.data.local.entities.Places
import com.example.uassist.data.remote.dto.toEntity
import com.example.uassist.repo.CityRepository
import com.example.uassist.repo.PlacesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    private val cityRepository: CityRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _state = MutableStateFlow(MapUiState())
    val state = _state.asStateFlow()

    fun loadHomePlaces(type: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            val userWithCity = userDao.getUserProfile().first()
            val city = userWithCity?.city
            val cityId = city?.id ?: return@launch

            //НЕ оновлюємо selectedCity окремо — робимо все разом в кінці
            val cached = placesRepository.getCachedPlaces(cityId, type).first()

            if (cached.isEmpty()) {
                _state.update { it.copy(selectedCity = city) } //місто тільки тут
                refreshPlaces(cityId, type)
            } else {
                //Місто + місця разом — карта центрується вже з маркерами
                _state.update { it.copy(places = cached, selectedCity = city, isLoading = false) }

                viewModelScope.launch {
                    placesRepository.fetchAndSavePlaces(cityId, type).onSuccess {
                        val fresh = placesRepository.getCachedPlaces(cityId, type).first()
                        if (fresh != _state.value.places) {
                            _state.update { it.copy(places = fresh) }
                        }
                    }
                }
            }
        }
    }


    private suspend fun refreshPlaces(cityId: Long, type: String) {
        val res = placesRepository.fetchAndSavePlaces(cityId, type)
        res.onFailure {
            _state.update { it.copy(isLoading = false, errorMessage = "Немає підключення до мережі") }
        }.onSuccess {
            //Після збереження — беремо з БД і одразу оновлюємо places + isLoading разом
            val fresh = placesRepository.getCachedPlaces(cityId, type).first()
            _state.update { it.copy(places = fresh, isLoading = false) }
        }
    }

    fun loadPlacesByGps(lat: Double, lng: Double, type: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            cityRepository.detectCity(lat, lng).onSuccess { detectedCity ->

                val currentCityId = _state.value.selectedCity?.id

                if (detectedCity.id == currentCityId) {
                    _state.update { it.copy(isLoading = false) }
                } else {
                    val placesRes = placesRepository.fetchPlacesOnly(detectedCity.id, type)
                    placesRes.onSuccess { list ->
                        _state.update { it.copy(
                            places = list.map { pl -> pl.toEntity(detectedCity.id) },
                            isLoading = false
                        )}
                    }
                }
            }.onFailure {exception ->
                _state.update { it.copy(isLoading = false, errorMessage = exception.message) }
            }
        }
    }
}

data class MapUiState(
    val places: List<Places> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedCity: City? = null
)

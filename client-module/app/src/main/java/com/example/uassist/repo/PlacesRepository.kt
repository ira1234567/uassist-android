package com.example.uassist.repo

import com.example.uassist.data.local.entities.Places
import com.example.uassist.data.remote.dto.PlaceDto
import kotlinx.coroutines.flow.Flow

interface PlacesRepository {

    suspend fun fetchAndSavePlaces(cityId: Long, type: String): Result<Unit>

    suspend fun fetchPlacesOnly(cityId: Long, type: String): Result<List<PlaceDto>>

    fun getCachedPlaces(cityId: Long, type: String): Flow<List<Places>>
}
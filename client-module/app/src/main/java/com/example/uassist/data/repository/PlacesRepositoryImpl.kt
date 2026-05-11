package com.example.uassist.data.repository

import com.example.uassist.data.local.dao.PlacesDao
import com.example.uassist.data.local.entities.Places
import com.example.uassist.data.remote.api.PlaceApi
import com.example.uassist.data.remote.dto.PlaceDto
import com.example.uassist.data.remote.dto.toEntity
import com.example.uassist.repo.PlacesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PlacesRepositoryImpl @Inject constructor(
    private val api: PlaceApi,
    private val placesDao: PlacesDao
) : PlacesRepository {

    override suspend fun fetchAndSavePlaces(cityId: Long, type: String): Result<Unit> {
        return try {
            val response = api.getPlaces(cityId, type)
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                val entities = dtos.map { it.toEntity(cityId) }

                placesDao.deletePlacesByCategory(cityId, type)
                placesDao.insertPlaces(entities)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchPlacesOnly(cityId: Long, type: String): Result<List<PlaceDto>> {
        return try {
            val response = api.getPlaces(cityId, type)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Error"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCachedPlaces(cityId: Long, type: String): Flow<List<Places>> {
        return placesDao.getPlacesByCityAndType(cityId, type)
    }
}
package com.example.uassist.data.repository

import com.example.uassist.data.remote.api.AidApi
import com.example.uassist.data.remote.dto.AidApplicationResponse
import com.example.uassist.data.remote.dto.AidApplyRequest
import com.example.uassist.data.remote.dto.AidOfferResponse
import com.example.uassist.data.remote.dto.PickupPointDto
import com.example.uassist.repo.AidRepository
import javax.inject.Inject

class AidRepositoryImpl @Inject constructor(
    private val api: AidApi
) : AidRepository {

    override suspend fun getOffers(): Result<List<AidOfferResponse>> {
        return try {
            val response = api.getOffers()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPoints(offerId: Long): Result<List<PickupPointDto>> {
        return try {
            val response = api.getPoints(offerId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Не вдалося завантажити адреси"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun applyForAid(offerId: Long, pointId: Long): Result<Unit> {
        return try {
            val response = api.applyForAid(AidApplyRequest(offerId, pointId))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Помилка при подачі заявки"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMyApplications(): Result<List<AidApplicationResponse>> {
        return try {
            val response = api.getMyApplications()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
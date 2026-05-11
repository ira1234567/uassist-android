package com.example.uassist.repo

import com.example.uassist.data.remote.dto.AidApplicationResponse
import com.example.uassist.data.remote.dto.AidOfferResponse
import com.example.uassist.data.remote.dto.PickupPointDto

interface AidRepository {
    suspend fun getOffers(): Result<List<AidOfferResponse>>

    suspend fun getPoints(offerId: Long): Result<List<PickupPointDto>>

    suspend fun applyForAid(offerId: Long, pointId: Long): Result<Unit>

    suspend fun getMyApplications(): Result<List<AidApplicationResponse>>
}
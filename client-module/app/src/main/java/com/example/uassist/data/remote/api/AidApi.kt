package com.example.uassist.data.remote.api

import com.example.uassist.data.remote.dto.AidApplicationResponse
import com.example.uassist.data.remote.dto.AidApplyRequest
import com.example.uassist.data.remote.dto.AidOfferResponse
import com.example.uassist.data.remote.dto.PickupPointDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AidApi {

    @GET("/api/aid/offers")
    suspend fun getOffers(): Response<List<AidOfferResponse>>

    @GET("/api/aid/points")
    suspend fun getPoints(
        @Query("offerId") offerId: Long
    ): Response<List<PickupPointDto>>

    @POST("/api/aid/apply")
    suspend fun applyForAid(
        @Body request: AidApplyRequest
    ): Response<Unit>

    @GET("/api/aid/my-applications")
    suspend fun getMyApplications(): Response<List<AidApplicationResponse>>
}
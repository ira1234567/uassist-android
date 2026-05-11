package com.example.uassist.data.remote.api

import com.example.uassist.data.remote.dto.CityDto
import com.example.uassist.data.remote.dto.PlaceDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PlaceApi {
    @GET("/api/places")
    suspend fun getPlaces(
        @Query("cityId") cityId: Long,
        @Query("type") type: String
    ): Response<List<PlaceDto>>
}
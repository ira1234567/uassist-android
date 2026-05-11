package com.example.uassist.data.remote.api

import com.example.uassist.data.remote.dto.CityDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface CityApi {

    @GET("/api/cities")
    suspend fun getCities(): Response<List<CityDto>>

    @POST("/api/user/city")
    suspend fun selectCity(@Query("cityId") id: Long): Response<Unit>

    @GET("/api/detect")
    suspend fun detectCity(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): Response<CityDto>
}
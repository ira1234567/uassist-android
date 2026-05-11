package com.example.uassist.data.remote.api

import com.example.uassist.data.remote.dto.UserDto
import com.example.uassist.data.remote.dto.UserProfileDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/auth/login")
    suspend fun login(): Response<UserDto>

    @PATCH("/api/auth/user/profile")
    suspend fun updateProfile(@Body dto: UserProfileDto): Response<UserDto>

}
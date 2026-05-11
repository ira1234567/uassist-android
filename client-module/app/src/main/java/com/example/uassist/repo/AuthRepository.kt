package com.example.uassist.repo

import com.example.uassist.data.local.entities.UserWithCity
import com.example.uassist.data.remote.dto.UserDto
import com.example.uassist.data.remote.dto.UserProfileDto
import com.google.firebase.auth.AuthCredential
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, pass: String): Result<UserDto>
    suspend fun register(email: String, pass: String): Result<Unit>
    suspend fun silentLogin(): Result<UserDto>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun googleSignIn(credential: AuthCredential)

    suspend fun updateProfile(dto: UserProfileDto): Result<UserDto>

    suspend fun saveUserToCache(dto: UserDto)

    fun getUserProfile(): Flow<UserWithCity?>
}
package com.example.uassist.data.repository

import androidx.room.PrimaryKey
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.local.entities.City
import com.example.uassist.data.local.entities.UserProfile
import com.example.uassist.data.local.entities.UserWithCity
import com.example.uassist.data.remote.api.AuthApi
import com.example.uassist.data.remote.dto.CityDto
import com.example.uassist.data.remote.dto.UserDto
import com.example.uassist.data.remote.dto.UserProfileDto
import com.example.uassist.repo.AuthRepository
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val api: AuthApi,
    private val userDao: UserDao
): AuthRepository {
    override suspend fun login(email: String, pass: String):Result<UserDto> {
        return try{
            auth.signInWithEmailAndPassword(email, pass).await()
            val response = api.login()
            if(response.isSuccessful && response.body() != null){
                val user = response.body()!!
                saveUserToCache(user)
                Result.success(user)
            }else{
                Result.failure(Exception("Server error ${response.code()}"))
            }
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun register(email: String, pass: String): Result<Unit>{
        return try {
            auth.createUserWithEmailAndPassword(email, pass).await()
            auth.currentUser?.sendEmailVerification()?.await()
            auth.signOut()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    override suspend fun silentLogin(): Result<UserDto> {
        try {
            val response = api.login()
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                saveUserToCache(dto)
                return Result.success(dto)
            }
        } catch (e: Exception) {
        }
        return getLocalUser()?.let {
            Result.success(it)
        } ?: Result.failure(Exception("Помилка мережі та пустий кеш"))
    }
    override suspend fun resetPassword(email: String):Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun googleSignIn(credential: AuthCredential) {
        TODO("Not yet implemented")
    }


     override suspend fun saveUserToCache(dto: UserDto) {
        val cityIdForUser: Long? = if (dto.city != null) {
            val cityEntity = City(
                id = dto.city.id,
                name = dto.city.name,
                lat = dto.city.lat,
                lng = dto.city.lng
            )

            userDao.insertCity(cityEntity)
            dto.city.id
        } else {
            null
        }
        val userEntity = UserProfile(
            id = 1,
            serverUserId = dto.id,
            email = dto.email,
            name = dto.name,
            phone=dto.phone,
            vpoNumber = dto.vpoNumber,
            cityId = cityIdForUser
        )

        userDao.insertUser(userEntity)
    }

    private suspend fun getLocalUser(): UserDto? {
        val cached = userDao.getUserProfile().first()

        if (cached == null) return null

        return UserDto(
            id = cached.user.serverUserId,
            email = cached.user.email,
            name = cached.user.name,
            phone = cached.user.phone,
            vpoNumber = cached.user.vpoNumber,
            city = cached.city?.let {
                CityDto(it.id, it.name, it.lat, it.lng)
            }
        )
    }


    override suspend fun updateProfile(dto: UserProfileDto): Result<UserDto> {
        return try {
            val response = api.updateProfile(dto)
            if (response.isSuccessful && response.body() != null) {
                val freshUser = response.body()!!

                saveUserToCache(freshUser)

                Result.success(freshUser)
            } else {
                Result.failure(Exception("Помилка оновлення: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }





    override fun getUserProfile(): Flow<UserWithCity?> = userDao.getUserProfile()
}



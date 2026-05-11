package com.example.uassist.data.repository

import android.util.Log
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.local.entities.City
import com.example.uassist.data.remote.api.CityApi
import com.example.uassist.data.remote.dto.CityDto
import com.example.uassist.repo.CityRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CityRepositoryImpl @Inject constructor(
    private val api: CityApi,
    private val userDao: UserDao
) : CityRepository {

    override suspend fun getRemoteCities(): Result<List<CityDto>> {
        return try {
            val response = api.getCities()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Помилка завантаження міст"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveSelectedCity(city: CityDto): Result<Unit> {
        return try {
            val response = api.selectCity(city.id)
            if (response.isSuccessful) {
                userDao.insertCity(
                    City(city.id, city.name, city.lat, city.lng)
                )
                val currentProfile = userDao.getUserProfile().first()
                currentProfile?.let {
                    userDao.insertUser(it.user.copy(cityId = city.id))
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Сервер не зберіг місто"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun detectCity(lat: Double, lng: Double): Result<CityDto> {
        return try {
            val res = api.detectCity(lat,lng)
            Log.d("MapDebug", "detectCity response: code=${res.code()}, body=${res.body()}")
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(Exception("Регіон не визначено"))
        } catch (e: Exception) { Result.failure(e) }
    }
}
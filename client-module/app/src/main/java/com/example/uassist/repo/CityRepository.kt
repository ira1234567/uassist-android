package com.example.uassist.repo

import com.example.uassist.data.remote.dto.CityDto

interface CityRepository {
    suspend fun getRemoteCities(): Result<List<CityDto>>
    suspend fun saveSelectedCity(city: CityDto): Result<Unit>
    suspend fun detectCity(lat: Double, lng: Double): Result<CityDto>
}
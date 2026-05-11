package com.example.uassist.data.remote.dto

data class UserDto(
    val id: Long,
    val email: String,
    val name: String?,
    val phone: String?,
    val vpoNumber: String?,
    val city: CityDto?
)
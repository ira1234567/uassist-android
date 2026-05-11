package com.example.uassist.data.remote.dto

import com.example.uassist.data.local.entities.Places

data class PlaceDto(
    val id: Long,
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val type: String
)
fun PlaceDto.toEntity(cityId: Long) = Places(
    id = this.id,
    name = this.name,
    address = this.address,
    lat = this.lat,
    lng = this.lng,
    type = this.type,
    cityId = cityId
)
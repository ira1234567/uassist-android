package com.example.uassist.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cities")
data class City(
    @PrimaryKey val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double
)
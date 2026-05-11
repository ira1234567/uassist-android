package com.example.uassist.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "places",
    foreignKeys = [
        ForeignKey(
            entity = City::class,
            parentColumns = ["id"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["cityId"])]
)
data class Places(
    @PrimaryKey val id: Long,
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val type: String,
    val cityId: Long
)

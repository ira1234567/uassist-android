package com.example.uassist.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class UserWithCity(
    @Embedded val user: UserProfile,

    @Relation(
        parentColumn = "cityId",
        entityColumn = "id"
    )
    val city: City?
)
package com.example.uassist.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey


@Entity(
    tableName = "user_profile",
    foreignKeys = [
        ForeignKey(
            entity = City::class,
            parentColumns = ["id"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserProfile(
    @PrimaryKey val id: Long = 1,
    val serverUserId: Long,
    val email: String,
    val name: String?,
    val phone: String?,
    val vpoNumber: String?,

    val cityId: Long?
)

package com.example.uassist.data.remote.dto

data class AidApplicationResponse(
    val id: Long,
    val offerTitle: String,
    val status: String,
    val adminComment: String?,
    val updatedAt: String
)
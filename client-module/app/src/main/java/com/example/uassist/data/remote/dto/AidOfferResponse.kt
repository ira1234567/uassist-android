package com.example.uassist.data.remote.dto

data class AidOfferResponse(
    val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val endDate: String?,
    val userStatus: String?
)

package com.example.uassist.data.remote.dto

data class NewsDto (
    val id: Long,
    val title: String,
    val description: String,
    val publishedAt: String,
    val cityId: Long
)
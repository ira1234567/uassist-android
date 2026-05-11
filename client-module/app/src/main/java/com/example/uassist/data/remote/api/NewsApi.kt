package com.example.uassist.data.remote.api

import com.example.uassist.data.remote.dto.NewsDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("/api/news")
    suspend fun getNews(
        @Query("date") date: String? = null
    ): Response<List<NewsDto>>
}
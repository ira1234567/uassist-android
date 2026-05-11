package com.example.uassist.repo

import com.example.uassist.data.remote.dto.NewsDto


interface NewsRepository {
    suspend fun getNews(date: String? = null): Result<List<NewsDto>>
}
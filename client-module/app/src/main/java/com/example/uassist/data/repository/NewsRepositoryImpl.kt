package com.example.uassist.data.repository

import com.example.uassist.data.remote.api.NewsApi
import com.example.uassist.data.remote.dto.NewsDto
import com.example.uassist.repo.NewsRepository
import javax.inject.Inject


class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApi
) : NewsRepository {


    override suspend fun getNews(date: String?): Result<List<NewsDto>> {
        return try {
            val response = api.getNews(date)
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Помилка: ${response.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }
}
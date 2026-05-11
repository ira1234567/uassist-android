package com.example.uassist.di

import com.example.uassist.data.repository.AidRepositoryImpl
import com.example.uassist.repo.AuthRepository
import com.example.uassist.data.repository.AuthRepositoryImpl
import com.example.uassist.data.repository.CityRepositoryImpl
import com.example.uassist.data.repository.NewsRepositoryImpl
import com.example.uassist.data.repository.PlacesRepositoryImpl
import com.example.uassist.repo.AidRepository
import com.example.uassist.repo.CityRepository
import com.example.uassist.repo.NewsRepository
import com.example.uassist.repo.PlacesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent



@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun authRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    fun cityRepository(impl: CityRepositoryImpl): CityRepository

    @Binds
    fun placesRepository(impl: PlacesRepositoryImpl): PlacesRepository

    @Binds
    fun aidRepository(impl: AidRepositoryImpl): AidRepository

    @Binds
    fun newsRepository(impl: NewsRepositoryImpl): NewsRepository
}
package com.example.uassist.di

import android.content.Context
import androidx.room.Room
import com.example.uassist.data.local.dao.PlacesDao
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.local.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "uassist_db"
        ).build()
    }

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao {
        return db.userDao()
    }

    @Provides
    fun providePlacesDao(db: AppDatabase): PlacesDao {
        return db.placesDao()
    }
}
package com.example.uassist.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.uassist.data.local.dao.PlacesDao
import com.example.uassist.data.local.dao.UserDao
import com.example.uassist.data.local.entities.City
import com.example.uassist.data.local.entities.Places
import com.example.uassist.data.local.entities.UserProfile

@Database(
    version = 1,
    entities = [UserProfile::class, City::class, Places::class]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun placesDao(): PlacesDao
}
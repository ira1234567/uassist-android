package com.example.uassist.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.uassist.data.local.entities.Places
import kotlinx.coroutines.flow.Flow

@Dao
interface PlacesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaces(places: List<Places>)

    @Query("SELECT * FROM places WHERE cityId = :cityId AND type = :type")
    fun getPlacesByCityAndType(cityId: Long, type: String): Flow<List<Places>>

    @Query("DELETE FROM places WHERE cityId = :cityId AND type = :type")
    suspend fun deletePlacesByCategory(cityId: Long, type: String)
}
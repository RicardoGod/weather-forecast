package com.androidquest.weathermate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteCityDao {

    @Query("SELECT * FROM favorite_cities ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<FavoriteCityEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(city: FavoriteCityEntity): Long

    @Query("DELETE FROM favorite_cities WHERE latitude = :latitude AND longitude = :longitude")
    suspend fun deleteByLocation(latitude: Double, longitude: Double)
}

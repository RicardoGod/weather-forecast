package com.androidquest.weathermate.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Uma linha por localização: o índice único impede duplicados. */
@Entity(
    tableName = "favorite_cities",
    indices = [Index(value = ["latitude", "longitude"], unique = true)]
)
data class FavoriteCityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double
)

package com.androidquest.weathermate.data.repository

import com.androidquest.weathermate.domain.model.City
import kotlinx.coroutines.flow.Flow

/** Cidades favoritas guardadas no dispositivo. */
interface FavoritesRepository {
    /** Emite a lista sempre que a base de dados muda. */
    fun observeFavorites(): Flow<List<City>>
    suspend fun addFavorite(city: City)
    suspend fun removeFavorite(city: City)
}

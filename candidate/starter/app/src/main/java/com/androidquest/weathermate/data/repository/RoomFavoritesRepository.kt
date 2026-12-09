package com.androidquest.weathermate.data.repository

import com.androidquest.weathermate.data.local.FavoriteCityDao
import com.androidquest.weathermate.data.local.FavoriteCityEntity
import com.androidquest.weathermate.domain.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFavoritesRepository(
    private val dao: FavoriteCityDao
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<City>> =
        dao.observeAll().map { entities -> entities.map { it.toCity() } }

    override suspend fun addFavorite(city: City) {
        // Índice único por localização + IGNORE: não cria duplicados.
        dao.insert(city.toEntity())
    }

    override suspend fun removeFavorite(city: City) {
        dao.deleteByLocation(city.latitude, city.longitude)
    }

    private fun FavoriteCityEntity.toCity() = City(
        name = name,
        country = country,
        latitude = latitude,
        longitude = longitude
    )

    private fun City.toEntity() = FavoriteCityEntity(
        name = name,
        country = country,
        latitude = latitude,
        longitude = longitude
    )
}

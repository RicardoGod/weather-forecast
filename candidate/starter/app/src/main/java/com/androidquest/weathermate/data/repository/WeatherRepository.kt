package com.androidquest.weathermate.data.repository

import com.androidquest.weathermate.domain.model.City
import com.androidquest.weathermate.domain.model.CurrentWeather
import com.androidquest.weathermate.domain.model.DailyForecast

/**
 * Contrato dos dados de tempo. O ViewModel só conhece esta interface:
 * trocar a API ou o mock não mexe na UI.
 */
interface WeatherRepository {
    suspend fun searchCities(query: String): List<City>
    suspend fun getWeather(city: City): WeatherSnapshot
}

data class WeatherSnapshot(
    val current: CurrentWeather,
    val forecast: List<DailyForecast>
)

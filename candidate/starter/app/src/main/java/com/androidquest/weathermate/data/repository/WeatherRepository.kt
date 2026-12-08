package com.androidquest.weathermate.data.viewModel

import com.androidquest.weathermate.model.City
import com.androidquest.weathermate.model.CurrentWeather
import com.androidquest.weathermate.model.DailyForecast


interface WeatherRepository {
    suspend fun searchCities(query: String): List<City>
    suspend fun getWeather(city: City): WeatherSnapshot
}

data class WeatherSnapshot(
    val current: CurrentWeather,
    val forecast: List<DailyForecast>
)
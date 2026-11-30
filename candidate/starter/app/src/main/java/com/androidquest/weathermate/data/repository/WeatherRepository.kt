package com.androidquest.weathermate.data.viewModel



import com.androidquest.weathermate.model.City
import com.androidquest.weathermate.model.CurrentWeather
import com.androidquest.weathermate.model.DailyForecast

/**
 * Contrato do repositório. A UI e o ViewModel só conhecem esta interface:
 * trocar o mock pela API real é só mudar a implementação.
 */
interface WeatherRepository {
    suspend fun searchCities(query: String): List<City>
    suspend fun getWeather(city: City): WeatherSnapshot
}

data class WeatherSnapshot(
    val current: CurrentWeather,
    val forecast: List<DailyForecast>
)

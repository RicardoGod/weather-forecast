package com.androidquest.weathermate.data.mock

import com.androidquest.weathermate.data.repository.WeatherRepository
import com.androidquest.weathermate.data.repository.WeatherSnapshot
import com.androidquest.weathermate.domain.model.City
import com.androidquest.weathermate.domain.model.CurrentWeather
import com.androidquest.weathermate.domain.model.DailyForecast

/**
 * Dados fictícios para previews e testes (Missão 07). Não é usado no app em execução.
 */
object MockWeatherData : WeatherRepository {

    private val cities = listOf(
        City("Lisboa", "Portugal", 38.7223, -9.1393),
        City("Porto", "Portugal", 41.1579, -8.6291),
        City("Coimbra", "Portugal", 40.2033, -8.4103),
        City("Faro", "Portugal", 37.0194, -7.9322)
    )

    val lisbonCurrent = CurrentWeather(
        city = "Lisboa",
        temperature = 22,
        feelsLike = 23,
        windSpeed = 12,
        description = "Parcialmente nublado",
        max = 24,
        min = 17
    )

    val lisbonForecast = listOf(
        DailyForecast("Ter", "Sol", 24, 17),
        DailyForecast("Qua", "Nuvens", 23, 16),
        DailyForecast("Qui", "Chuva ligeira", 20, 15),
        DailyForecast("Sex", "Sol", 25, 18)
    )

    override suspend fun searchCities(query: String): List<City> =
        cities.filter { it.name.contains(query.trim(), ignoreCase = true) }

    override suspend fun getWeather(city: City): WeatherSnapshot =
        WeatherSnapshot(current = lisbonCurrent.copy(city = city.name), forecast = lisbonForecast)
}

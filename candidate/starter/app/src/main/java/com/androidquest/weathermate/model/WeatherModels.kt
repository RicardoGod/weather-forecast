package com.androidquest.weathermate.model


data class City(
    val name: String,
    val country: String?,
    val latitude: Double,
    val longitude: Double
)

data class DailyForecast(
    val day: String,
    val condition: String,
    val maxTemperature: Int,
    val minTemperature: Int
)

data class CurrentWeather(
    val city: String,
    val temperature: Int,
    val feelsLike: Int,
    val windSpeed: Int,
    val description: String,
    val max: Int,
    val min: Int
)
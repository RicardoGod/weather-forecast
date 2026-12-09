package com.androidquest.weathermate.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Geocoding: quando não há resultados, o campo "results" nem sequer existe. Por isso é nullable. */
@Serializable
data class GeocodingResponseDto(
    val results: List<GeocodingResultDto>? = null
)

@Serializable
data class GeocodingResultDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null
)

@Serializable
data class ForecastResponseDto(
    val current: CurrentDto? = null,
    val daily: DailyDto? = null
)

@Serializable
data class CurrentDto(
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("wind_speed_10m") val windSpeed: Double,
    @SerialName("weather_code") val weatherCode: Int
)

@Serializable
data class DailyDto(
    val time: List<String> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList(),
    @SerialName("temperature_2m_max") val maxTemperature: List<Double> = emptyList(),
    @SerialName("temperature_2m_min") val minTemperature: List<Double> = emptyList()
)
